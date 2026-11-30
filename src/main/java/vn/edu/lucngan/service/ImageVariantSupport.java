package vn.edu.lucngan.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Resolves lightweight thumbnail image variants when available under {@code static/images/thumbs/},
 * falling back cleanly to the original public image path otherwise.
 */
@Component("imageVariants")
public class ImageVariantSupport {
    private static final Pattern STATIC_WEBP = Pattern.compile("^/images/([a-z0-9-]{1,64}\\.webp)$");
    private final Map<String, Boolean> thumbAvailability = new ConcurrentHashMap<>();

    public String thumbPath(String publicPath) {
        if (publicPath == null || publicPath.isBlank()) {
            return publicPath;
        }
        var matcher = STATIC_WEBP.matcher(publicPath.strip());
        if (!matcher.matches()) {
            return publicPath;
        }
        String fileName = matcher.group(1);
        return hasThumbFile(fileName) ? "/images/thumbs/" + fileName : publicPath;
    }

    public boolean hasThumbVariant(String publicPath) {
        if (publicPath == null || publicPath.isBlank()) {
            return false;
        }
        var matcher = STATIC_WEBP.matcher(publicPath.strip());
        return matcher.matches() && hasThumbFile(matcher.group(1));
    }

    private boolean hasThumbFile(String fileName) {
        return thumbAvailability.computeIfAbsent(fileName,
                name -> new ClassPathResource("static/images/thumbs/" + name).exists());
    }
}
