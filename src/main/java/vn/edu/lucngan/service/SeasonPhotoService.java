package vn.edu.lucngan.service;

import java.io.IOException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.SeasonContentRepository;

@Service
public class SeasonPhotoService {
    private final SeasonContentRepository repository;
    private final LocalImageStorage storage;

    public SeasonPhotoService(SeasonContentRepository repository, LocalImageStorage storage) {
        this.repository = repository;
        this.storage = storage;
    }

    public void upload(MultipartFile file, String caption, String alt, String source, int order,
                       boolean illustration) throws IOException {
        validateMetadata(caption, alt, source, order);
        var image = storage.store(LocalImageStorage.Folder.SEASON, file);
        try {
            repository.addPhoto(image.key(), image.contentType(), caption.strip(), alt.strip(),
                    cleanSource(source), order, illustration);
        } catch (RuntimeException exception) {
            try {
                storage.delete(LocalImageStorage.Folder.SEASON, image.key());
            } catch (IOException cleanupFailure) {
                exception.addSuppressed(cleanupFailure);
            }
            throw exception;
        }
    }

    public boolean edit(long id, String caption, String alt, String source, int order, boolean illustration) {
        validateMetadata(caption, alt, source, order);
        return repository.editPhoto(id, caption.strip(), alt.strip(), cleanSource(source), order, illustration) > 0;
    }

    public boolean changeStatus(long id, PublicationStatus status) {
        return repository.changePhotoStatus(id, status.name()) > 0;
    }

    @Transactional
    public void setCover(long id) {
        if (repository.selectCover(id) == 0) {
            throw new IllegalArgumentException("Chọn một ảnh đã công bố để dùng làm ảnh bìa.");
        }
    }

    public Optional<LocalImageStorage.ImageFile> findFile(long id, boolean publishedOnly) {
        return repository.uploadedPhoto(id, publishedOnly)
                .flatMap(photo -> storage.read(LocalImageStorage.Folder.SEASON, photo.assetName()));
    }

    private static void validateMetadata(String caption, String alt, String source, int order) {
        if (caption.isBlank() || caption.length() > 160 || alt.isBlank() || alt.length() > 220) {
            throw new IllegalArgumentException("Nhập chú thích tối đa 160 ký tự và mô tả ảnh tối đa 220 ký tự.");
        }
        if (!source.isBlank() && (source.length() > 1500 || !SeasonSchedule.isHttpsSource(source.strip()))) {
            throw new IllegalArgumentException("Nguồn ảnh cần là đường dẫn HTTPS hợp lệ.");
        }
        if (order < 0) {
            throw new IllegalArgumentException("Thứ tự ảnh phải từ 0 trở lên.");
        }
    }

    private static String cleanSource(String source) {
        return source.isBlank() ? null : source.strip();
    }
}
