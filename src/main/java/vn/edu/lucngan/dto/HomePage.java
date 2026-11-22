package vn.edu.lucngan.dto;

import java.util.List;

public record HomePage(
        PageContent hero,
        PageContent about,
        PageContent season,
        PageContent specialtiesOverview,
        List<Specialty> featuredSpecialties,
        List<Destination> destinations,
        List<PageContent> itineraries,
        List<PageContent> travelTips,
        EditorialEntry leadArticle,
        List<EditorialEntry> guideArticles,
        List<EditorialEntry> featuredPhotos,
        SeasonSchedule seasonSchedule,
        String seasonScheduleLabel
) {
}
