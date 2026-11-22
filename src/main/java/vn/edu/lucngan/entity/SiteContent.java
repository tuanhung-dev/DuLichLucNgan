package vn.edu.lucngan.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "SiteContents", schema = "dbo")
public class SiteContent {
    @Id
    @Column(name = "content_key", nullable = false, length = 32)
    private String key;

    @Nationalized
    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Nationalized
    @Column(name = "description", nullable = false, length = 800)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private PublicationStatus status;

    protected SiteContent() {
    }

    public String getKey() {
        return key;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}
