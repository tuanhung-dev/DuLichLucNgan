package vn.edu.lucngan.service;

import org.junit.jupiter.api.Test;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.FieldHub;

import static org.assertj.core.api.Assertions.assertThat;

class FieldHubCatalogTest {

    private final FieldHubCatalog catalog = new FieldHubCatalog();

    @Test
    void everyDestinationAndSpecialtyHasVerifiedFieldHubsWithHttpsSources() {
        assertThat(catalog.allHubs()).hasSizeGreaterThanOrEqualTo(11);
        for (FieldHub hub : catalog.allHubs()) {
            assertThat(hub.slug()).matches("[a-z0-9]+(?:-[a-z0-9]+)*");
            assertThat(hub.name()).isNotBlank();
            assertThat(hub.roleBadge()).isNotBlank();
            assertThat(hub.location()).isNotBlank();
            assertThat(hub.highlight()).isNotBlank();
            assertThat(hub.visitorGuide()).isNotBlank();
            assertThat(hub.verifiedSourceUrl()).startsWith("https://");
        }

        for (var detail : DestinationDemo.PLACES) {
            String slug = detail.place().slug();
            assertThat(catalog.forDestination(slug))
                    .as("Field hubs for destination " + slug)
                    .isNotEmpty();
        }

        for (var product : SpecialtyReadings.previewProducts()) {
            String slug = product.slug();
            assertThat(catalog.forSpecialty(slug))
                    .as("Field hubs for specialty " + slug)
                    .isNotEmpty();
            assertThat(catalog.priceAndQualityNoteFor(product)).isNotBlank();
        }
    }

    @Test
    void everyDestinationCategoryProvidesThreeDailyTimeSlotGuides() {
        for (DestinationCategory category : DestinationCategory.values()) {
            var slots = catalog.timeSlotsFor(category);
            assertThat(slots).hasSize(3);
            assertThat(slots).allSatisfy(slot -> {
                assertThat(slot.window()).isNotBlank();
                assertThat(slot.title()).isNotBlank();
                assertThat(slot.weatherNote()).isNotBlank();
                assertThat(slot.activityAdvice()).isNotBlank();
            });
        }
    }
}
