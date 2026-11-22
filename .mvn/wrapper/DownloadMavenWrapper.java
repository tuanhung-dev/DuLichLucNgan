import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Properties;
import java.util.jar.JarFile;

public class DownloadMavenWrapper {
    public static void main(String[] args) {
        try {
            download(Path.of(args[0]));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Maven Wrapper download was interrupted.");
            System.exit(1);
        } catch (IOException | IllegalArgumentException exception) {
            System.err.printf("Cannot download Apache Maven Wrapper (%s). Check Maven Central access or use an installed Maven.%n",
                    exception.getClass().getSimpleName());
            System.exit(1);
        }
    }

    private static void download(Path directory) throws IOException, InterruptedException {
        var settings = new Properties();
        try (var input = Files.newInputStream(directory.resolve("maven-wrapper.properties"))) {
            settings.load(input);
        }

        var wrapperUri = URI.create(settings.getProperty("wrapperUrl", ""));
        if (!"https".equalsIgnoreCase(wrapperUri.getScheme())) {
            throw new IOException("Maven Wrapper URL must use HTTPS.");
        }

        var temporaryJar = Files.createTempFile(directory, "wrapper-", ".part");
        try {
            var client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(12))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();
            var request = HttpRequest.newBuilder(wrapperUri).timeout(Duration.ofSeconds(30)).build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofFile(temporaryJar));
            if (response.statusCode() != 200) {
                throw new IOException("Maven Central returned HTTP " + response.statusCode());
            }
            try (var jar = new JarFile(temporaryJar.toFile())) {
                if (jar.getJarEntry("org/apache/maven/wrapper/MavenWrapperMain.class") == null) {
                    throw new IOException("Maven Wrapper launcher is missing from the download.");
                }
            }
            Files.move(temporaryJar, directory.resolve("maven-wrapper.jar"), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryJar);
        }
    }
}
