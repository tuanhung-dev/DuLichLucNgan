package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import vn.edu.lucngan.dto.FourSeason;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.repository.DestinationRepository;
import vn.edu.lucngan.repository.SpecialtyRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FourSeasonsCatalogTest {
    @Test
    void highlightsCurrentSeasonAndRespectsPublishedSections() {
        var destinations = new DestinationCatalog(mock(DestinationRepository.class));
        var specialties = new SpecialtyCatalog(mock(SpecialtyRepository.class));
        var content = mock(SiteContentService.class);
        var visits = mock(SeasonVisitService.class);

        when(visits.today()).thenReturn(LocalDate.of(2026, 6, 15));
        when(content.findPublished("SEASON")).thenReturn(Optional.of(new PageContent("Mùa vải chín", "Mô tả")));
        when(content.findPublished("SPECIALTIES")).thenReturn(Optional.of(new PageContent("Đặc sản", "Mô tả")));

        var catalog = new FourSeasonsCatalog(destinations, specialties, content, visits);
        var seasons = catalog.seasons();

        assertThat(seasons).extracting(FourSeason::id).containsExactly("xuan", "ha", "thu", "dong");
        assertThat(seasons).filteredOn(FourSeason::current).extracting(FourSeason::id).containsExactly("ha");

        var summer = seasons.get(1);
        assertThat(summer.primaryPath()).isEqualTo("/mua-vai-chin");
        assertThat(summer.specialties()).extracting(FourSeason.LinkItem::path).contains("/dac-san/vai-thieu");
        assertThat(summer.places()).extracting(FourSeason.LinkItem::path).contains("/dia-diem/vuon-vai-luc-ngan");

        when(visits.today()).thenReturn(LocalDate.of(2026, 11, 20));
        when(content.findPublished("SEASON")).thenReturn(Optional.empty());
        when(content.findPublished("SPECIALTIES")).thenReturn(Optional.empty());

        var winterFallback = catalog.seasons();
        assertThat(winterFallback).filteredOn(FourSeason::current).extracting(FourSeason::id).containsExactly("dong");
        assertThat(winterFallback.get(1).primaryPath()).isEqualTo("/dia-diem?nhom=vuon-cay");
        assertThat(winterFallback.get(1).specialties()).isEmpty();
    }
}
