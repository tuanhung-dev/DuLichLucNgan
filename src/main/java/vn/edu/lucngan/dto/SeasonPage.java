package vn.edu.lucngan.dto;

import java.util.List;

public record SeasonPage(PageContent intro, List<PageContent> cultivation,
                         List<PageContent> experiences, List<PageContent> itinerary,
                         SeasonPhoto cover, List<SeasonPhoto> photos, boolean specialtiesPublished,
                         List<SeasonGuideSection> guide) {
}
