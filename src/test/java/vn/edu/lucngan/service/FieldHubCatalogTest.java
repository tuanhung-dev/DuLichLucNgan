package vn.edu.lucngan.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.FieldHub;
import vn.edu.lucngan.dto.FieldHubForm;
import vn.edu.lucngan.dto.ManagedFieldHub;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.FieldHubRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    @Test
    void databaseModeReadsPublishedHubsAndFallsBackSafelyOnLegacyDatabase() {
        var repository = mock(FieldHubRepository.class);
        var dbCatalog = new FieldHubCatalog(repository);

        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available()).thenReturn(false);
        assertThat(dbCatalog.databaseReady()).isFalse();
        assertThat(dbCatalog.allForAdmin("", Optional.empty())).isEmpty();
        assertThat(dbCatalog.forDestination("lang-nghe-mi-chu")).isNotEmpty();
        assertThat(dbCatalog.forSpecialty("mi-chu")).isNotEmpty();

        var sqlHub = new FieldHub(
                "htx-sql-thu-nghiem",
                "HTX Nông sản Lục Ngạn SQL",
                "HTX OCOP",
                "Xã Hồng Giang",
                "Liên kết vùng trồng và chế biến vải thiều.",
                "Gọi trước 1 ngày khi đi theo đoàn.",
                List.of("vuon-vai-luc-ngan"),
                List.of("vai-thieu"),
                "Cổng thông tin Bắc Ninh",
                "https://dulichbacninh.gov.vn/htx-thu-nghiem"
        );
        when(repository.available()).thenReturn(true);
        when(repository.findPublished()).thenReturn(List.of(sqlHub));

        assertThat(dbCatalog.databaseReady()).isTrue();
        assertThat(dbCatalog.allHubs()).containsExactly(sqlHub);
        assertThat(dbCatalog.forDestination("vuon-vai-luc-ngan")).containsExactly(sqlHub);
        assertThat(dbCatalog.forSpecialty("vai-thieu")).containsExactly(sqlHub);
        assertThat(dbCatalog.forSpecialty("mi-chu")).isEmpty();
    }

    @Test
    void adminCreateAndStatusToggleValidateSlugsAndHttpsSources() {
        var repository = mock(FieldHubRepository.class);
        var dbCatalog = new FieldHubCatalog(repository);
        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available()).thenReturn(true);
        when(repository.insert(any())).thenReturn(15);
        when(repository.updateStatus(15, PublicationStatus.PUBLISHED)).thenReturn(1);

        var badUrl = new FieldHubForm();
        badUrl.setName("HTX Thử nghiệm");
        badUrl.setRoleBadge("HTX");
        badUrl.setLocation("Hồng Giang");
        badUrl.setHighlight("Nổi bật");
        badUrl.setVisitorGuide("Hướng dẫn");
        badUrl.setSourceUrl("http://insecure.example.org");
        assertThatThrownBy(() -> dbCatalog.create(badUrl))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("https://");

        var valid = new FieldHubForm();
        valid.setName("HTX Vải thiều Hồng Giang");
        valid.setRoleBadge("HTX VietGAP");
        valid.setLocation("Xã Hồng Giang");
        valid.setHighlight("Vườn vải đạt chuẩn.");
        valid.setVisitorGuide("Liên hệ trước 1 ngày.");
        valid.setDestinationSlugs("vuon-vai-luc-ngan, ho-khuon-than, vuon-vai-luc-ngan");
        valid.setSpecialtySlugs(" vai-thieu  vai-chin-som ");
        valid.setSourceLabel("Báo Nhân Dân");
        valid.setSourceUrl("https://nhandan.vn/vai-thieu");
        valid.setStatus(PublicationStatus.DRAFT);

        assertThat(dbCatalog.create(valid)).isEqualTo(15);
        var captor = ArgumentCaptor.forClass(ManagedFieldHub.Draft.class);
        verify(repository).insert(captor.capture());
        assertThat(captor.getValue().slug()).isEqualTo("htx-vai-thieu-hong-giang");
        assertThat(captor.getValue().destinationSlugs()).isEqualTo("vuon-vai-luc-ngan,ho-khuon-than");
        assertThat(captor.getValue().specialtySlugs()).isEqualTo("vai-thieu,vai-chin-som");
        assertThat(captor.getValue().status()).isEqualTo(PublicationStatus.DRAFT);

        dbCatalog.changeStatus(15, PublicationStatus.PUBLISHED);
        verify(repository).updateStatus(15, PublicationStatus.PUBLISHED);

        when(repository.findAll()).thenReturn(List.of(new ManagedFieldHub(15,
                new FieldHub("htx-vai-thieu-hong-giang", "HTX Vải thiều Hồng Giang", "HTX VietGAP",
                        "Xã Hồng Giang", "Vườn vải đạt chuẩn.", "Liên hệ trước.",
                        List.of("vuon-vai-luc-ngan"), List.of("vai-thieu"),
                        "Báo Nhân Dân", "https://nhandan.vn/vai-thieu"),
                20, PublicationStatus.PUBLISHED, LocalDateTime.of(2026, 11, 23, 6, 0))));
        assertThat(dbCatalog.allForAdmin("hong giang", Optional.of(PublicationStatus.PUBLISHED))).hasSize(1);
    }
}
