package vn.edu.lucngan.service;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.entity.SiteContent;
import vn.edu.lucngan.repository.SiteContentRepository;

@Service
@Profile("sqlserver")
public class SqlServerSiteContentService implements SiteContentService {
    private final SiteContentRepository repository;

    public SqlServerSiteContentService(SiteContentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PageContent> findPublished(String key) {
        return repository.findByKeyAndStatus(key, PublicationStatus.PUBLISHED)
                .map(SqlServerSiteContentService::toPageContent);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, PageContent> findPublished(Collection<String> keys) {
        if (keys.isEmpty()) {
            return Map.of();
        }
        return repository.findAllByKeyInAndStatus(keys, PublicationStatus.PUBLISHED).stream()
                .collect(Collectors.toUnmodifiableMap(SiteContent::getKey, SqlServerSiteContentService::toPageContent));
    }

    private static PageContent toPageContent(SiteContent content) {
        return new PageContent(content.getTitle(), content.getDescription());
    }
}
