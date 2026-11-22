package vn.edu.lucngan.service;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.repository.SiteContentDraftRepository;

@Service
public class SiteContentEditor {
    private final SiteContentDraftRepository drafts;
    private final SiteContentService site;

    public SiteContentEditor(SiteContentDraftRepository drafts, SiteContentService site) {
        this.drafts = drafts;
        this.site = site;
    }

    public boolean available() {
        return drafts.available();
    }

    public Optional<PageContent> draft(String key) {
        return drafts.draft(key);
    }

    public Optional<PageContent> publicCopy(String key) {
        return site.findPublished(key);
    }

    @Transactional
    public void saveDraft(String key, String title, String description) {
        drafts.saveDraft(key, new PageContent(title.strip(), description.strip()));
    }

    @Transactional
    public boolean publishDraft(String key) {
        var draft = drafts.lockedDraft(key);
        if (draft.isEmpty()) {
            return false;
        }
        drafts.publish(key, draft.get());
        return true;
    }
}
