package vn.edu.lucngan.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.entity.SiteContent;

public interface SiteContentRepository extends JpaRepository<SiteContent, String> {
    Optional<SiteContent> findByKeyAndStatus(String key, PublicationStatus status);

    List<SiteContent> findAllByKeyInAndStatus(Collection<String> keys, PublicationStatus status);
}
