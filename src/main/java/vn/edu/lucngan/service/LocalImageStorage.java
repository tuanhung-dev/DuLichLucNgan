package vn.edu.lucngan.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LocalImageStorage {
    private final Path directory;
    private final long maxBytes;

    public LocalImageStorage(@Value("${app.upload-dir}") String uploads,
                             @Value("${spring.servlet.multipart.max-file-size}") String maxSize) {
        directory = Path.of(uploads).toAbsolutePath().normalize();
        maxBytes = DataSize.parse(maxSize).toBytes();
    }

    public StoredImage store(Folder folder, MultipartFile file) throws IOException {
        var format = validateFile(file);
        var targetDirectory = directory.resolve(folder.path);
        Files.createDirectories(targetDirectory);
        var key = UUID.randomUUID() + "." + format.extension;
        var target = targetDirectory.resolve(key);
        var temporary = Files.createTempFile(targetDirectory, "image-", ".part");
        try {
            try (var input = file.getInputStream()) {
                Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temporary, target);
        } catch (IOException | RuntimeException exception) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanupFailure) {
                exception.addSuppressed(cleanupFailure);
            }
            throw exception;
        }
        return new StoredImage(key, format.contentType);
    }

    public Optional<ImageFile> read(Folder folder, String key) {
        if (!validKey(key)) {
            return Optional.empty();
        }
        var path = directory.resolve(folder.path).resolve(key);
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            return Optional.empty();
        }
        var type = key.endsWith(".png") ? "image/png" : "image/jpeg";
        return Optional.of(new ImageFile(new FileSystemResource(path), type));
    }

    public void delete(Folder folder, String key) throws IOException {
        if (validKey(key)) {
            Files.deleteIfExists(directory.resolve(folder.path).resolve(key));
        }
    }

    public static boolean validKey(String key) {
        return key != null && key.matches("[0-9a-f-]{36}\\.(?:jpg|png)");
    }

    private ImageFormat validateFile(MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > maxBytes) {
            throw new IllegalArgumentException("Chọn ảnh trong giới hạn dung lượng tải lên đã cấu hình.");
        }
        var fileName = Optional.ofNullable(file.getOriginalFilename()).orElse("").toLowerCase(Locale.ROOT);
        ImageFormat format;
        if (fileName.endsWith(".png")) {
            format = new ImageFormat("png", "png", "image/png");
        } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            format = new ImageFormat("jpeg", "jpg", "image/jpeg");
        } else {
            throw new IllegalArgumentException("Chọn ảnh JPEG hoặc PNG.");
        }

        try (var input = file.getInputStream(); var image = ImageIO.createImageInputStream(input)) {
            if (image == null) {
                throw new IllegalArgumentException("Không đọc được nội dung ảnh.");
            }
            var readers = ImageIO.getImageReaders(image);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("Nội dung tệp không phải ảnh JPEG hoặc PNG.");
            }
            var reader = readers.next();
            try {
                if (!format.readerName.equalsIgnoreCase(reader.getFormatName())) {
                    throw new IllegalArgumentException("Phần mở rộng không khớp với nội dung ảnh.");
                }
                reader.setInput(image, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > 4096 || height > 4096
                        || (long) width * height > 16_000_000) {
                    throw new IllegalArgumentException("Ảnh cần cạnh tối đa 4096 px và không quá 16 triệu điểm ảnh.");
                }
                reader.read(0);
            } finally {
                reader.dispose();
            }
        }
        return format;
    }

    public enum Folder {
        SEASON("season"), SPECIALTIES("specialties"), DESTINATIONS("destinations"), TOURS("tours"),
        ARTICLES("articles"), GALLERY("gallery");

        private final String path;

        Folder(String path) {
            this.path = path;
        }
    }

    private record ImageFormat(String readerName, String extension, String contentType) {}
    public record StoredImage(String key, String contentType) {}
    public record ImageFile(FileSystemResource resource, String contentType) {}
}
