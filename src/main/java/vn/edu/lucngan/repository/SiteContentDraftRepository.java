package vn.edu.lucngan.repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.service.PreviewSiteContentService;

@Repository
public class SiteContentDraftRepository {
    private static final Map<String, PageContent> DEMO_DRAFTS = new ConcurrentHashMap<>();
    private final ObjectProvider<JdbcTemplate> jdbc;

    public SiteContentDraftRepository(ObjectProvider<JdbcTemplate> jdbc) {
        this.jdbc = jdbc;
    }

    public boolean databaseConfigured() {
        return jdbc.getIfAvailable() != null;
    }

    public boolean available() {
        var db = jdbc.getIfAvailable();
        if (db == null) {
            return true;
        }
        return Boolean.TRUE.equals(db.queryForObject("""
                SELECT CAST(CASE WHEN OBJECT_ID(N'dbo.SeasonDrafts', N'U') IS NOT NULL
                           THEN 1 ELSE 0 END AS BIT)
                """, Boolean.class));
    }

    public Optional<PageContent> draft(String key) {
        if (!databaseConfigured()) {
            return Optional.ofNullable(DEMO_DRAFTS.get(key));
        }
        return jdbc.getObject().query("""
                SELECT title, description FROM dbo.SeasonDrafts WHERE content_key = ?
                """, (rs, row) -> new PageContent(rs.getNString("title"), rs.getNString("description")), key)
                .stream().findFirst();
    }

    public void saveDraft(String key, PageContent draft) {
        if (!databaseConfigured()) {
            DEMO_DRAFTS.put(key, draft);
            return;
        }
        jdbc.getObject().update("""
                UPDATE dbo.SeasonDrafts WITH (UPDLOCK, HOLDLOCK)
                SET title = ?, description = ?, updated_at = SYSUTCDATETIME()
                WHERE content_key = ?;
                IF @@ROWCOUNT = 0
                    INSERT INTO dbo.SeasonDrafts (content_key, title, description) VALUES (?, ?, ?);
                """, draft.title(), draft.description(), key, key, draft.title(), draft.description());
    }

    public Optional<PageContent> lockedDraft(String key) {
        if (!databaseConfigured()) {
            return Optional.ofNullable(DEMO_DRAFTS.get(key));
        }
        return jdbc.getObject().query("""
                SELECT title, description FROM dbo.SeasonDrafts WITH (UPDLOCK, HOLDLOCK) WHERE content_key = ?
                """, (rs, row) -> new PageContent(rs.getNString("title"), rs.getNString("description")), key)
                .stream().findFirst();
    }

    public void publish(String key, PageContent draft) {
        if (!databaseConfigured()) {
            DEMO_DRAFTS.remove(key);
            PreviewSiteContentService.publish(key, draft);
            return;
        }
        var db = jdbc.getObject();
        db.update("""
                UPDATE dbo.SiteContents WITH (UPDLOCK, HOLDLOCK)
                SET title = ?, description = ?, status = 'PUBLISHED', updated_at = SYSUTCDATETIME()
                WHERE content_key = ?;
                IF @@ROWCOUNT = 0
                    INSERT INTO dbo.SiteContents (content_key, title, description, status)
                    VALUES (?, ?, ?, 'PUBLISHED');
                """, draft.title(), draft.description(), key, key, draft.title(), draft.description());
        db.update("DELETE FROM dbo.SeasonDrafts WHERE content_key = ?", key);
    }
}
