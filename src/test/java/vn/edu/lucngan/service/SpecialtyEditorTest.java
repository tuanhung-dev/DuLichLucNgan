package vn.edu.lucngan.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.mock.web.MockMultipartFile;
import vn.edu.lucngan.dto.ManagedSpecialty;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.SpecialtyCategory;
import vn.edu.lucngan.dto.SpecialtyForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.SpecialtyRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SpecialtyEditorTest {
    @TempDir Path uploads;
    private final SpecialtyRepository repository = mock(SpecialtyRepository.class);

    @Test
    void insertsDraftWithStableSlugAndOptionalPrice() throws Exception {
        var editor = editor();
        when(repository.insertDraft(any(Specialty.class), eq(50))).thenReturn(17);

        assertThat(editor.create(form("", ""), null)).isEqualTo(17);
        verify(repository).insertDraft(argThat(item -> item.slug().equals("dac-san-moi") && item.price() == null), eq(50));

        assertThatThrownBy(() -> editor.create(form("25000", "http://example.com"), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void staleUpdateRemovesOnlyItsNewUnreferencedImage() throws Exception {
        var item = new Specialty("dac-san-moi", "Đặc sản mới", SpecialtyCategory.FRUIT, "Lục Ngạn",
                "Mô tả", "Chi tiết", "cam.webp", null, null, null, null, null, false);
        var current = new ManagedSpecialty(2, item, PublicationStatus.PUBLISHED, 50, 3, LocalDateTime.now());
        when(repository.update(eq(2), eq(3), any(Specialty.class), eq(50))).thenReturn(false);
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB), "png", bytes);
        var upload = new MockMultipartFile("image", "vua.png", "image/png", bytes.toByteArray());

        assertThatThrownBy(() -> editor().edit(current, 3, form("", ""), upload, false))
                .isInstanceOf(OptimisticLockingFailureException.class);
        try (var stored = Files.list(uploads.resolve("specialties"))) {
            assertThat(stored.count()).isZero();
        }
    }

    @Test
    void emptySqlCatalogDoesNotShowHiddenSeedProducts() {
        when(repository.findPublished()).thenReturn(Optional.of(List.of()));
        var catalog = new SpecialtyCatalog(repository);
        assertThat(catalog.featured()).isEmpty();
        assertThat(catalog.find("vai-thieu")).isEmpty();
        assertThat(SpecialtyEditor.canTransition(PublicationStatus.ARCHIVED, PublicationStatus.PUBLISHED)).isFalse();
        assertThat(SpecialtyEditor.canTransition(PublicationStatus.ARCHIVED, PublicationStatus.DRAFT)).isTrue();
    }

    @Test
    void validatesAndNormalizesRichSpecialtyProfile() throws Exception {
        var editor = editor();
        when(repository.insertDraft(any(Specialty.class), eq(35))).thenReturn(21);

        var richForm = new SpecialtyForm("", "Rượu men lá Kiên Thành", SpecialtyCategory.PROCESSED,
                "Xã Kiên Thành, Lục Ngạn", "Rượu thảo mộc truyền thống.", "Thưởng thức điều độ.",
                "", "", "", "", 35, false,
                "OCOP 4 sao · Men lá rừng", "Quanh năm", "1, 2, 12, 1",
                "Câu chuyện ủ men lá của đồng bào vùng cao.",
                "Trong vắt, thơm dịu thảo mộc.",
                "Hái lá rừng: Chọn hơn 20 loại lá thuốc.\nChưng cất: Cất lửa nhỏ đều.",
                "Dùng trong dịp lễ hội.",
                "Đựng chum sành nơi thoáng mát.",
                "ho-cam-son");

        assertThat(editor.create(richForm, null)).isEqualTo(21);
        verify(repository).insertDraft(argThat(item ->
                item.category() == SpecialtyCategory.PROCESSED
                        && "1,2,12".equals(item.effectiveProfile().harvestMonths())
                        && item.effectiveProfile().steps().size() == 2
                        && "Hái lá rừng".equals(item.effectiveProfile().steps().get(0).title())
                        && "ho-cam-son".equals(item.effectiveProfile().safeDestinationSlug())), eq(35));

        var invalidMonthForm = new SpecialtyForm("", "Đặc sản lỗi tháng", SpecialtyCategory.CUISINE,
                "Lục Ngạn", "Mô tả", "Chi tiết", "", "", "", "", 50, false,
                "", "", "6,13", "", "", "", "", "", "");
        assertThatThrownBy(() -> editor.create(invalidMonthForm, null))
                .isInstanceOf(IllegalArgumentException.class);

        var invalidDestSlugForm = new SpecialtyForm("", "Đặc sản lỗi slug", SpecialtyCategory.CUISINE,
                "Lục Ngạn", "Mô tả", "Chi tiết", "", "", "", "", 50, false,
                "", "", "6,7", "", "", "", "", "", "Invalid Slug!");
        assertThatThrownBy(() -> editor.create(invalidDestSlugForm, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private SpecialtyEditor editor() {
        return new SpecialtyEditor(repository, new LocalImageStorage(uploads.toString(), "5MB"));
    }

    private static SpecialtyForm form(String price, String priceSource) {
        return new SpecialtyForm("", "Đặc sản mới", SpecialtyCategory.FRUIT, "Lục Ngạn", "Mô tả", "Chi tiết",
                "", price, "kg", priceSource, 50, true);
    }
}
