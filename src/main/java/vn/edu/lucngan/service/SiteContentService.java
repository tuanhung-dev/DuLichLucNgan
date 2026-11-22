package vn.edu.lucngan.service;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import vn.edu.lucngan.dto.PageContent;

public interface SiteContentService {
    Optional<PageContent> findPublished(String key);

    Map<String, PageContent> findPublished(Collection<String> keys);
}
