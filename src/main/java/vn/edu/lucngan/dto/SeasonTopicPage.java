package vn.edu.lucngan.dto;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import vn.edu.lucngan.dto.TopicContentSupport.FactItem;
import vn.edu.lucngan.entity.PublicationStatus;

public record SeasonTopicPage(
        String topicKey,
        String slug,
        String eyebrow,
        String title,
        String subtitle,
        String coverImage,
        String coverAlt,
        String keyFacts,
        String deepDiveTitle,
        String deepDiveBody,
        String checklistTitle,
        String checklistItems,
        String linkedDestinations,
        String linkedSpecialties,
        String linkedArticles,
        int sortOrder,
        PublicationStatus status
) {
    public String coverPath() {
        return TopicContentSupport.coverPath(coverImage, "/images/vuon-vai.webp");
    }

    public String detailPath() {
        return "/mua-vai-chin/" + slug;
    }

    public Optional<SeasonGuideSection.Topic> guideTopic() {
        if (topicKey == null || topicKey.isBlank()) {
            return Optional.empty();
        }
        return Arrays.stream(SeasonGuideSection.Topic.values())
                .filter(topic -> topic.name().equalsIgnoreCase(topicKey.strip()))
                .findFirst();
    }

    public List<FactItem> factItems() {
        return TopicContentSupport.parseItems(keyFacts);
    }

    public List<String> deepDiveParagraphs() {
        return TopicContentSupport.splitParagraphs(deepDiveBody);
    }

    public List<FactItem> checklistEntries() {
        return TopicContentSupport.parseItems(checklistItems);
    }

    public List<String> destinationSlugs() {
        return TopicContentSupport.parseSlugs(linkedDestinations);
    }

    public List<String> specialtySlugs() {
        return TopicContentSupport.parseSlugs(linkedSpecialties);
    }

    public List<String> articleSlugs() {
        return TopicContentSupport.parseSlugs(linkedArticles);
    }
}
