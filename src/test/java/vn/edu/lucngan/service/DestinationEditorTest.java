package vn.edu.lucngan.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.DestinationForm;
import vn.edu.lucngan.dto.ManagedDestination;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.DestinationRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DestinationEditorTest {
    @TempDir
    Path uploads;

    private final DestinationRepository repository = mock(DestinationRepository.class);
    private final Destination old = DestinationDemo.PLACES.get(0).place();
    private final Destination.Content draft = DestinationDemo.PLACES.get(2).place().content();

    @Test
    void savesDraftWithoutPublishingAndPromotesSelectedCoverOnlyOnPublish() {
        when(repository.lock(old.id())).thenReturn(Optional.of(managed(null, null, 1)));
        editor().saveDraft(old.id(), 1, DestinationForm.from(old.slug(), draft));
        verify(repository).saveDraft(old.id(), draft);
        verify(repository, never()).publish(anyInt(), any(), any());

        var kept = new ManagedDestination.Photo(old.cover(), true, true);
        var replacement = new ManagedDestination.Photo(
                DestinationDemo.PLACES.get(2).place().cover(), true, false);
        when(repository.lock(old.id())).thenReturn(Optional.of(managed(draft, replacement.image().id(), 2)));
        when(repository.photos(old.id())).thenReturn(List.of(kept, replacement));

        editor().publish(old.id(), 2);

        verify(repository).publish(old.id(), draft, replacement.image().id());
    }

    @Test
    void staleChangesAndPhotosFromAnotherPlaceAreRejected() {
        when(repository.lock(old.id())).thenReturn(Optional.of(managed(null, null, 3)));
        assertThatThrownBy(() -> editor().publish(old.id(), 2))
                .isInstanceOf(OptimisticLockingFailureException.class);
        assertThatThrownBy(() -> editor().selectCover(old.id(), 3, 77))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("không thuộc địa điểm");
        verify(repository, never()).setDraftCover(old.id(), 77L);
    }

    @Test
    void removesTemporaryUploadWhenRevisionChanged() throws IOException {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB), "png", bytes);
        var image = new MockMultipartFile("image", "anh.png", "image/png", bytes.toByteArray());
        when(repository.lock(old.id())).thenReturn(Optional.of(managed(null, null, 3)));

        assertThatThrownBy(() -> editor().upload(old.id(), 2, image, "Ảnh hồ", null, 10, true))
                .isInstanceOf(OptimisticLockingFailureException.class);

        try (var files = Files.list(uploads.resolve("destinations"))) {
            assertThat(files.toList()).isEmpty();
        }
    }

    @Test
    void acceptsOnlyVerifiedMapsLinkShapes() {
        assertThat(DestinationForm.googleMapsUrl("https://www.google.com/maps/place/Luc+Ngan")).isNotNull();
        assertThat(DestinationForm.googleMapsUrl("https://maps.app.goo.gl/example")).isNotNull();
        assertThat(DestinationForm.googleMapsUrl("https://www.google.com.example.org/maps/place/Luc+Ngan")).isNull();
        assertThat(DestinationForm.googleMapsUrl("http://www.google.com/maps/place/Luc+Ngan")).isNull();
    }

    @Test
    void validatesRichDestinationProfileAndSpecialtySlugs() {
        when(repository.create(eq("den-ha-test"), any(Destination.Content.class))).thenReturn(19);
        var richForm = new DestinationForm("den-ha-test", "Đền Hả thử nghiệm", DestinationCategory.HERITAGE,
                "Xã Hồng Giang", "Ngôi đền cổ", "Mô tả chi tiết di tích.", "", "", 70, false,
                "Tháng Giêng", "07:30 - 11:00", "1 - 2 giờ", "Cách Chũ ~5 km",
                "Câu chuyện lịch sử thời Lý.", "Chiêm bái: Tham quan đền cổ.\nLễ hội: Mùng 8 tháng Giêng.",
                "Đi theo QL31.", "Ăn mặc lịch sự.", "vai-thieu, mi-chu, vai-thieu");

        assertThat(editor().create(richForm)).isEqualTo(19);
        verify(repository).create(eq("den-ha-test"), argThat(content ->
                content.category() == DestinationCategory.HERITAGE
                        && "vai-thieu,mi-chu".equals(content.effectiveProfile().specialtySlugs())
                        && content.effectiveProfile().highlightItems().size() == 2
                        && "Chiêm bái".equals(content.effectiveProfile().highlightItems().get(0).title())));

        var invalidSlugs = new DestinationForm("den-loi", "Đền lỗi", DestinationCategory.HERITAGE,
                "Lục Ngạn", "Mô tả", "Chi tiết", "", "", 70, false,
                "", "", "", "", "", "", "", "", "Sai Định Dạng!");
        assertThatThrownBy(() -> editor().create(invalidSlugs))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validatesAndNormalizesGeographicCoordinates() {
        when(repository.create(eq("diem-ban-do"), any(Destination.Content.class))).thenReturn(25);
        var onlyLat = new DestinationForm("diem-thieu", "Thiếu kinh độ", DestinationCategory.LANDSCAPE,
                "Lục Ngạn", "Mô tả", "Chi tiết", "", "", 70, false,
                "", "", "", "", "", "", "", "", "", "21.4092", "");
        assertThatThrownBy(() -> editor().create(onlyLat))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("kinh độ");

        var outOfRange = new DestinationForm("diem-loi", "Ngoài phạm vi", DestinationCategory.LANDSCAPE,
                "Lục Ngạn", "Mô tả", "Chi tiết", "", "", 70, false,
                "", "", "", "", "", "", "", "", "", "95.0", "106.5618");
        assertThatThrownBy(() -> editor().create(outOfRange))
                .isInstanceOf(IllegalArgumentException.class);

        var valid = new DestinationForm("diem-ban-do", "Điểm bản đồ", DestinationCategory.LANDSCAPE,
                "Lục Ngạn", "Mô tả", "Chi tiết", "", "", 70, false,
                "", "", "", "", "", "", "", "", "", "21,409200", "106.561800");
        assertThat(editor().create(valid)).isEqualTo(25);
        verify(repository).create(eq("diem-ban-do"), argThat(content ->
                content.effectiveProfile().hasCoordinates()
                        && Double.valueOf(21.4092).equals(content.effectiveProfile().latitude())
                        && Double.valueOf(106.5618).equals(content.effectiveProfile().longitude())));
    }

    private ManagedDestination managed(Destination.Content proposed, Long preferredCover, int revision) {
        return new ManagedDestination(old.id(), old.slug(), PublicationStatus.PUBLISHED, revision,
                old.content(), proposed, old.cover().id(), preferredCover);
    }

    @SuppressWarnings("unchecked")
    private DestinationEditor editor() {
        PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
        when(transactions.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
        ObjectProvider<PlatformTransactionManager> provider = mock(ObjectProvider.class);
        when(provider.getObject()).thenReturn(transactions);
        return new DestinationEditor(repository, new LocalImageStorage(uploads.toString(), "5MB"), provider);
    }
}
