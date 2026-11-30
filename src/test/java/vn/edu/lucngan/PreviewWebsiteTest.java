package vn.edu.lucngan;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PreviewWebsiteTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void defaultProfileRendersPublicPagesWithoutDatabase() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khám phá Lục Ngạn – mùa vải chín")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin#lich-mua-vai\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin#ghe-vuon-vai\"")))
                .andExpect(content().string(containsString("Lịch mùa vải đang được cập nhật")))
                .andExpect(content().string(containsString("Hồ Khuôn Thần")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("id=\"lich-trinh\"")))
                .andExpect(content().string(containsString("data-gallery-dialog")));
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/dac-san")).andExpect(status().isOk());
    }

    @Test
    void homeTopicInformationPagesRenderFullDetailsAndCrossLinks() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Các trang thông tin chuyên sâu về Du lịch Lục Ngạn")))
                .andExpect(content().string(containsString("3 hướng khám phá Lục Ngạn gợi ý cho chuyến đi đầu tiên")))
                .andExpect(content().string(containsString("Hỏi đáp nhanh cho người lần đầu đến Lục Ngạn")))
                .andExpect(content().string(containsString("href=\"/trang-chu/chuyen-de/tong-quan-vung-dat-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/trang-chu/chuyen-de/hanh-trinh-bon-mua-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/trang-chu/chuyen-de/tam-diem-mua-vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/trang-chu/chuyen-de/he-sinh-thai-dac-san-va-qua-tang\"")))
                .andExpect(content().string(containsString("href=\"/trang-chu/chuyen-de/du-lich-sinh-thai-va-di-san\"")))
                .andExpect(content().string(containsString("href=\"/trang-chu/chuyen-de/len-ke-hoach-va-cung-duong-tu-di\"")))
                .andExpect(content().string(not(containsString("href=\"/tour/mot-buoi-ghe-vuon-vai\""))))
                .andExpect(content().string(not(containsString("/dang-ky-tham-quan"))));

        mvc.perform(get("/trang-chu"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/")));

        mvc.perform(get("/trang-chu/chuyen-de"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/#chuyen-de-trang-chu")));

        mvc.perform(get("/trang-chu/chuyen-de/tong-quan-vung-dat-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bức tranh toàn cảnh Lục Ngạn: Địa hình đồi – hồ – thung lũng và cập nhật địa giới")))
                .andExpect(content().string(containsString("4 điều cần biết ngay trong lần đầu tìm hiểu Lục Ngạn")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/doc-lich-mua-vai-luc-ngan\"")));

        mvc.perform(get("/trang-chu/chuyen-de/hanh-trinh-bon-mua-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("4 cách chọn mùa ghé thăm Lục Ngạn hợp gu trải nghiệm")))
                .andExpect(content().string(containsString("href=\"/dia-diem/doi-cam-buoi-tan-moc\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/mat-ong\"")));

        mvc.perform(get("/trang-chu/chuyen-de/tam-diem-mua-vai-thieu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 nguyên tắc để một buổi tham quan mùa vải diễn ra suôn sẻ")))
                .andExpect(content().string(containsString("Chỉ dẫn địa lý số 107")));

        mvc.perform(get("/trang-chu/chuyen-de/he-sinh-thai-dac-san-va-qua-tang"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 kinh nghiệm chọn mua và tách đóng gói quà mang về an toàn")))
                .andExpect(content().string(containsString("href=\"/dac-san/mi-chu\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/lang-nghe-mi-chu\"")));

        mvc.perform(get("/trang-chu/chuyen-de/du-lich-sinh-thai-va-di-san"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 lưu ý khi tham quan vùng hồ, di tích và chợ phiên bản địa")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-cam-son\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/xoi-ngu-sac-banh-trung-kien\"")));

        mvc.perform(get("/trang-chu/chuyen-de/len-ke-hoach-va-cung-duong-tu-di"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 bước hoàn thiện kế hoạch tự túc trước ngày lên đường")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuan-bi-cho-chuyen-di-trong-ngay\"")));

        mvc.perform(get("/trang-chu/chuyen-de/khong-ton-tai")).andExpect(status().isNotFound());
    }

    @Test
    void editorialPagesCanBeFilteredAndLinkedFromHome() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/bai-viet/chuan-bi-chuyen-tham-vuon-vai\"")))
                .andExpect(content().string(containsString("Tìm hiểu đặc sản")))
                .andExpect(content().string(containsString("Xem lịch trình tham khảo")))
                .andExpect(content().string(not(containsString("href=\"/tour/mot-buoi-ghe-vuon-vai\""))))
                .andExpect(content().string(not(containsString("/dang-ky-tham-quan"))));
        mvc.perform(get("/bai-viet").param("q", "dac san").param("chu-de", "cam-nang"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chọn đặc sản mang về làm quà")))
                .andExpect(content().string(not(containsString("Chuẩn bị cho chuyến thăm vườn vải"))));
        mvc.perform(get("/bai-viet/chuan-bi-chuyen-tham-vuon-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Trước khi đi, hỏi nhà vườn")));
        mvc.perform(get("/bai-viet/khong-ton-tai")).andExpect(status().isNotFound());

        mvc.perform(get("/thu-vien").param("chu-de", "phong-canh"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mặt hồ giữa đồi")))
                .andExpect(content().string(containsString("Nguyễn Thành Sơn · Cổng Thông tin Du lịch Bắc Ninh")))
                .andExpect(content().string(containsString("data-gallery-dialog")))
                .andExpect(content().string(not(containsString("Vườn vải vào mùa"))));
        mvc.perform(get("/thu-vien/anh/1")).andExpect(status().isNotFound());
        mvc.perform(get("/admin/thu-vien/anh/1")).andExpect(status().is3xxRedirection());
    }

    @Test
    void editorialOverviewGroupsPublishedArticlesAndPhotosAndFollowsCuratedLinks() throws Exception {
        mvc.perform(get("/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cẩm nang Lục Ngạn")))
                .andExpect(content().string(containsString("id=\"chu-de-mua-vai\"")))
                .andExpect(content().string(containsString("id=\"chu-de-cam-nang\"")))
                .andExpect(content().string(containsString("id=\"chu-de-tin-tuc\"")));
        mvc.perform(get("/bai-viet/tu-vuon-vai-den-ho-khuon-than"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("href=\"/thu-vien?chu-de=phong-canh\"")));
        mvc.perform(get("/bai-viet/ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dac-san/mi-chu\"")));
        mvc.perform(get("/thu-vien"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"chu-de-mua-vai\"")))
                .andExpect(content().string(containsString("id=\"chu-de-dac-san\"")))
                .andExpect(content().string(containsString("data-gallery-group=\"phong-canh\"")))
                .andExpect(content().string(containsString("data-gallery-next")));
    }

    @Test
    void guideTopicInformationPagesRenderFullDetailsAndCrossLinks() throws Exception {
        mvc.perform(get("/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Các trang thông tin chuyên sâu về Cẩm nang Lục Ngạn")))
                .andExpect(content().string(containsString("3 bước chuẩn bị nhanh trước giờ khởi hành")))
                .andExpect(content().string(containsString("Hỏi đáp nhanh về Cẩm nang &amp; Kế hoạch chuyến đi")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuyen-de/lich-trinh-tu-di-mot-ngay\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuyen-de/hanh-trinh-cuoi-tuan-cam-son\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuyen-de/kinh-nghiem-di-cung-gia-dinh-tre-nho\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuyen-de/cam-nang-di-luc-ngan-bon-mua\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuyen-de/meo-chup-anh-va-mang-qua-ve\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuyen-de/cap-nhat-thong-tin-va-nguon-chinh-thuc\"")));

        mvc.perform(get("/bai-viet/chuyen-de"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/bai-viet#chuyen-de-cam-nang")));

        mvc.perform(get("/bai-viet/chuyen-de/lich-trinh-tu-di-mot-ngay"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Thiết kế chuyến đi Lục Ngạn nửa ngày và 1 ngày trọn vẹn")))
                .andExpect(content().string(containsString("5 bước lập lịch trình tự đi 1 ngày không bị cập rập")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuan-bi-cho-chuyen-di-trong-ngay\"")));

        mvc.perform(get("/bai-viet/chuyen-de/hanh-trinh-cuoi-tuan-cam-son"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 việc cần chuẩn bị cho chuyến đi cuối tuần lên vùng cao")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-cam-son\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/xoi-ngu-sac-banh-trung-kien\"")));

        mvc.perform(get("/bai-viet/chuyen-de/kinh-nghiem-di-cung-gia-dinh-tre-nho"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 nguyên tắc an toàn khi đưa gia đình và nhóm đông đi trải nghiệm")))
                .andExpect(content().string(containsString("href=\"/dia-diem/sinh-thai-bau-tien\"")));

        mvc.perform(get("/bai-viet/chuyen-de/cam-nang-di-luc-ngan-bon-mua"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("4 gợi ý chọn thời điểm đi Lục Ngạn đúng sở thích của bạn")))
                .andExpect(content().string(containsString("href=\"/dac-san/mat-ong\"")));

        mvc.perform(get("/bai-viet/chuyen-de/meo-chup-anh-va-mang-qua-ve"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 quy tắc vàng khi chụp ảnh và đóng gói đặc sản mang về")))
                .andExpect(content().string(containsString("href=\"/bai-viet/bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa\"")));

        mvc.perform(get("/bai-viet/chuyen-de/cap-nhat-thong-tin-va-nguon-chinh-thuc"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("4 bước kiểm chứng thông tin trước khi chốt kế hoạch khởi hành")))
                .andExpect(content().string(containsString("Thông tin hành chính xã Lục Ngạn (tỉnh Bắc Ninh)")));

        mvc.perform(get("/bai-viet/chuyen-de/khong-ton-tai")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void editorialAdminShowsDatabaseSetupInPreview() throws Exception {
        mvc.perform(get("/admin/bai-viet")).andExpect(status().isOk())
                .andExpect(content().string(containsString("14_editorial_content.sql")));
        mvc.perform(get("/admin/trang-chu")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Quản trị trang chủ")));
        mvc.perform(get("/admin/trang-chu/chuyen-de")).andExpect(status().isOk())
                .andExpect(content().string(containsString("27_home_info_pages.sql")));
        mvc.perform(get("/admin/mua-vai-chin/chuyen-de")).andExpect(status().isOk())
                .andExpect(content().string(containsString("23_season_info_pages.sql")));
        mvc.perform(get("/admin/dac-san/chuyen-de")).andExpect(status().isOk())
                .andExpect(content().string(containsString("24_specialty_info_pages.sql")));
        mvc.perform(get("/admin/dia-diem/chuyen-de")).andExpect(status().isOk())
                .andExpect(content().string(containsString("25_destination_info_pages.sql")));
        mvc.perform(get("/admin/bai-viet/chuyen-de")).andExpect(status().isOk())
                .andExpect(content().string(containsString("26_article_info_pages.sql")));
        mvc.perform(get("/admin/thu-vien/chuyen-de")).andExpect(status().isNotFound());
    }

    @Test
    void contactHasPublicFormInPreview() throws Exception {
        mvc.perform(get("/lien-he")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Gửi tin nhắn")))
                .andExpect(content().string(containsString("Chế độ xem trước")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboardShowsPreviewSetupWhenDatabaseIsUnavailable() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Tổng quan quản trị")));
    }

    @Test
    void tourLinksToBookingAndExistingDestinationLinksStillPrefillTheForm() throws Exception {
        mvc.perform(get("/dang-ky-tham-quan").param("tour", "mot-ngay-qua-ho-va-lang-nghe")
                        .param("ngay", "2027-06-12").param("soNguoi", "3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("tour:mot-ngay-qua-ho-va-lang-nghe")))
                .andExpect(content().string(containsString("2027-06-12")))
                .andExpect(content().string(containsString("Đăng ký tham quan")));
        mvc.perform(get("/tour/mot-ngay-qua-ho-va-lang-nghe"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/dang-ky-tham-quan?tour=mot-ngay-qua-ho-va-lang-nghe")));
        mvc.perform(get("/dia-diem/ho-khuon-than"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/tour?diem=ho-khuon-than")))
                .andExpect(content().string(not(containsString("/dang-ky-tham-quan"))));
        mvc.perform(get("/dia-diem/ho-cam-son")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/tour?diem=ho-cam-son"))));
        mvc.perform(get("/dang-ky-tham-quan").param("diaDiem", "ho-khuon-than"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("dia-diem:ho-khuon-than")));
        mvc.perform(get("/dang-ky-tham-quan").param("tour", "tour-thu").param("diaDiem", "diem-thu"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/dang-ky-tham-quan/da-gui").param("ma", "LN-ABCDEF0123456789ABCD"))
                .andExpect(status().isNotFound());
    }

    @Test
    void toursCanBeFilteredBySeasonAndDestination() throws Exception {
        mvc.perform(get("/tour").param("mua", "vai").param("q", "vuon vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/tour/mot-buoi-ghe-vuon-vai\"")))
                .andExpect(content().string(not(containsString("href=\"/tour/mot-ngay-qua-ho-va-lang-nghe\""))));
        mvc.perform(get("/tour").param("diem", "ho-khuon-than"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/tour/mot-ngay-qua-ho-va-lang-nghe\"")));
    }

    @Test
    void tourShowsOrderedStopsAndWaitsForARealSeasonSchedule() throws Exception {
        mvc.perform(get("/tour/mot-buoi-ghe-vuon-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chờ công bố lịch mùa vải")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("data-gallery-dialog")))
                .andExpect(content().string(not(containsString("name=\"ngay\""))));
        mvc.perform(get("/tour/khong-ton-tai")).andExpect(status().isNotFound());
        mvc.perform(get("/tour/mot-buoi-ghe-vuon-vai/anh/1")).andExpect(status().isNotFound());
    }

    @Test
    void destinationsSearchByVietnameseNameAndGroup() throws Exception {
        mvc.perform(get("/dia-diem").param("q", "ho cam son").param("nhom", "canh-quan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-cam-son\"")))
                .andExpect(content().string(not(containsString("href=\"/dia-diem/ho-khuon-than\""))))
                .andExpect(content().string(not(containsString("href=\"/dia-diem/lang-nghe-mi-chu\""))));
        mvc.perform(get("/dia-diem").param("q", "ho cam son").param("nhom", "lang-nghe"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chưa có địa điểm phù hợp")));
    }

    @Test
    void destinationDetailShowsPublishedGalleryAndVerifiedLinks() throws Exception {
        mvc.perform(get("/dia-diem/vuon-vai-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-gallery-dialog")))
                .andExpect(content().string(containsString("Mùa vải thiều Lục Ngạn · Ảnh: Nguyễn Hữu Thông (Du lịch Bắc Ninh)")))
                .andExpect(content().string(containsString("Xem mùa vải chín")))
                .andExpect(content().string(containsString("Vẻ đẹp cảnh quan")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(not(containsString("Mở Google Maps"))));
        mvc.perform(get("/dia-diem/khong-ton-tai")).andExpect(status().isNotFound());
        mvc.perform(get("/dia-diem/vuon-vai-luc-ngan/anh/4")).andExpect(status().isNotFound());
    }

    @Test
    void destinationCatalogAndDetailShowcaseHeritageCultureAndLandscapes() throws Exception {
        mvc.perform(get("/dia-diem").param("nhom", "di-tich"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dia-diem/den-ha-hong-giang\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/chua-am-vai\"")));
        mvc.perform(get("/dia-diem").param("nhom", "van-hoa"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dia-diem/cho-phien-tan-son\"")));
        mvc.perform(get("/dia-diem/ho-khuon-than"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Thời điểm đẹp nhất")))
                .andExpect(content().string(containsString("Trải nghiệm &amp; Góc ngắm cảnh nổi bật")))
                .andExpect(content().string(containsString("Hướng dẫn di chuyển &amp; Đường đi")))
                .andExpect(content().string(containsString("Đặc sản gắn với vùng đất này")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(not(containsString("/dang-ky-tham-quan"))));
        mvc.perform(get("/dia-diem/den-ha-hong-giang"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vũ Thành")))
                .andExpect(content().string(containsString("154/QĐ")))
                .andExpect(content().string(containsString("href=\"/dac-san/mi-chu\"")));
        mvc.perform(get("/dia-diem/doi-cam-buoi-tan-moc"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Điểm du lịch sinh thái Hoa Quả Sơn")))
                .andExpect(content().string(containsString("00144")));
        mvc.perform(get("/dia-diem/ban-bac-hoa"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bản Bắc Hoa")))
                .andExpect(content().string(containsString("nhà trình tường")));
    }

    @Test
    void destinationTopicInformationPagesRenderFullDetailsAndCrossLinks() throws Exception {
        mvc.perform(get("/dia-diem"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Các trang thông tin chuyên sâu về Địa điểm Lục Ngạn")))
                .andExpect(content().string(containsString("3 cụm điểm đến ghép tuyến thuận đường từ Chũ")))
                .andExpect(content().string(containsString("Hỏi đáp nhanh về Điểm đến &amp; Di chuyển Lục Ngạn")))
                .andExpect(content().string(containsString("href=\"/dia-diem/chuyen-de/ho-nuoc-va-sinh-thai\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/chuyen-de/vuon-cay-an-qua-bon-mua\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/chuyen-de/lang-nghe-thu-duong\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/chuyen-de/di-tich-den-ha-chua-am-vai\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/chuyen-de/cho-phien-va-van-hoa-vung-cao\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/chuyen-de/cung-duong-va-di-chuyen\"")));

        mvc.perform(get("/dia-diem/chuyen-de"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/dia-diem#chuyen-de-dia-diem")));

        mvc.perform(get("/dia-diem/chuyen-de/ho-nuoc-va-sinh-thai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hồ Khuôn Thần &amp; Hồ Cấm Sơn: Hai mặt nước xanh giữa vùng đồi")))
                .andExpect(content().string(containsString("id=\"ban-do-chuyen-de\"")))
                .andExpect(content().string(containsString("5 lưu ý an toàn và giữ cảnh quan khi tham quan vùng hồ")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/tu-vuon-vai-den-ho-khuon-than\"")));

        mvc.perform(get("/dia-diem/chuyen-de/vuon-cay-an-qua-bon-mua"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Từ vườn vải Hồng Giang – Bầu Tiên đến thung lũng cam bưởi Tân Mộc")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/doi-cam-buoi-tan-moc\"")));

        mvc.perform(get("/dia-diem/chuyen-de/lang-nghe-thu-duong"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khám phá Làng nghề mì Chũ Thủ Dương và cung đường phía Nam cầu Chũ")))
                .andExpect(content().string(containsString("4 lưu ý thực tế khi tham quan cơ sở làm mì Chũ")))
                .andExpect(content().string(containsString("href=\"/dia-diem/lang-nghe-mi-chu\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/mi-chu\"")));

        mvc.perform(get("/dia-diem/chuyen-de/di-tich-den-ha-chua-am-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hành trình di tích Lục Ngạn: Đền Hả linh thiêng &amp; Chùa Am Vãi trên mây")))
                .andExpect(content().string(containsString("href=\"/dia-diem/den-ha-hong-giang\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/chua-am-vai\"")));

        mvc.perform(get("/dia-diem/chuyen-de/cho-phien-va-van-hoa-vung-cao"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("4 lưu ý văn hóa và thời gian khi ghé chợ phiên vùng cao")))
                .andExpect(content().string(containsString("href=\"/dia-diem/cho-phien-tan-son\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/xoi-ngu-sac-banh-trung-kien\"")));

        mvc.perform(get("/dia-diem/chuyen-de/cung-duong-va-di-chuyen"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("6 bước chuẩn bị đường đi và phương tiện trước khi khởi hành")))
                .andExpect(content().string(containsString("Thông tin hành chính xã Lục Ngạn")));

        mvc.perform(get("/dia-diem/chuyen-de/khong-ton-tai")).andExpect(status().isNotFound());
    }

    @Test
    void aboutPreviewShowsAllPublishedSectionsAndVisitLinks() throws Exception {
        mvc.perform(get("/gioi-thieu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/css/about.css\"")))
                .andExpect(content().string(containsString("href=\"#canh-quan\"")))
                .andExpect(content().string(containsString("id=\"van-hoa\"")))
                .andExpect(content().string(containsString("id=\"vai-thieu\"")))
                .andExpect(content().string(containsString("Giữa đồi vườn và mặt hồ")))
                .andExpect(content().string(containsString("Từ câu hát đến nghề làm mì")))
                .andExpect(content().string(containsString("Cây vải và nhịp sống nhà vườn")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin\"")))
                .andExpect(content().string(containsString("href=\"/dac-san\"")));
    }

    @Test
    void seasonPreviewRendersGalleryAndUnpublishedScheduleMessage() throws Exception {
        mvc.perform(get("/mua-vai-chin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lịch mùa vải đang được cập nhật")))
                .andExpect(content().string(containsString("id=\"lich-mua-vai\"")))
                .andExpect(content().string(containsString("Diễn biến mùa vải theo từng giai đoạn")))
                .andExpect(content().string(containsString("Phân biệt nhanh Vải chín sớm &amp; Vải thiều chính vụ")))
                .andExpect(content().string(containsString("Khung giờ tham khảo cho chuyến đi mùa vải trong ngày")))
                .andExpect(content().string(containsString("4 nguyên tắc giữ vải tươi khi mang đi xa")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/mat-ong\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/doc-lich-mua-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("Đặc sản mang về")))
                .andExpect(content().string(containsString("Cẩm nang mùa vải Lục Ngạn")))
                .andExpect(content().string(containsString("href=\"#mua-vai-2026\"")))
                .andExpect(content().string(containsString("Nhìn lại mùa vải 2026")))
                .andExpect(content().string(containsString("Hồ sơ đăng ký số 107 tại Nhật Bản")))
                .andExpect(content().string(containsString("href=\"#goi-y-lich-trinh\"")))
                .andExpect(content().string(containsString("data-gallery-dialog")))
                .andExpect(content().string(not(containsString("Gửi câu hỏi"))));
    }

    @Test
    void seasonTopicInformationPagesRenderFullDetailsAndCrossLinks() throws Exception {
        mvc.perform(get("/mua-vai-chin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Các trang thông tin chuyên sâu về Mùa vải chín")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin/nhip-mua-vai\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin/cau-chuyen-vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin/chuan-bi-ghe-vuon\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin/diem-dung-mua-vai\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin/mua-vai-mang-ve\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin/mua-vai-2026\"")));

        mvc.perform(get("/mua-vai-chin/nhip-mua-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Từ vải chín sớm đến chính vụ vải thiều")))
                .andExpect(content().string(containsString("Hiểu đúng nhịp chín của từng giống và từng triền đồi")))
                .andExpect(content().string(containsString("5 bước chốt ngày đi vườn vải chuẩn xác")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-chin-som\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/doc-lich-mua-vai-luc-ngan\"")));

        mvc.perform(get("/mua-vai-chin/cau-chuyen-vai-thieu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hồ sơ đăng ký số 107 tại Nhật Bản")))
                .andExpect(content().string(containsString("href=\"/bai-viet/hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan\"")));

        mvc.perform(get("/mua-vai-chin/chuan-bi-ghe-vuon"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("6 việc cần chuẩn bị trước khi vào vườn vải")));

        mvc.perform(get("/mua-vai-chin/diem-dung-mua-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("4 gợi ý ghép tuyến tự túc quanh mùa vải")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/ket-hop-hai-vai-voi-ho-cam-son-va-den-ha\"")));

        mvc.perform(get("/mua-vai-chin/mua-vai-mang-ve"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 bước chọn và bảo quản đặc sản mùa vải mang về")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu-say-kho\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa\"")));

        mvc.perform(get("/mua-vai-chin/mua-vai-2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nhìn lại niên vụ vải thiều Lục Ngạn năm 2026")))
                .andExpect(content().string(containsString("3.320 ha")))
                .andExpect(content().string(containsString("143 vườn")));

        mvc.perform(get("/mua-vai-chin/khong-ton-tai")).andExpect(status().isNotFound());

        mvc.perform(get("/bai-viet/hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chỉ dẫn địa lý")));
        mvc.perform(get("/bai-viet/bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("4–8°C")));
        mvc.perform(get("/bai-viet/ket-hop-hai-vai-voi-ho-cam-son-va-den-ha"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đền Hả")));
    }

    @Test
    void specialtiesSearchSupportsVietnameseWithoutAccents() throws Exception {
        mvc.perform(get("/dac-san").param("q", "mi chu").param("nhom", "mi-gao"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dac-san/mi-chu\"")))
                .andExpect(content().string(containsString("Đọc nhanh")))
                .andExpect(content().string(containsString("Ở Thủ Dương, người thợ bắt đầu một mẻ mì")))
                .andExpect(content().string(not(containsString("href=\"/dac-san/mat-ong\""))));
    }

    @Test
    void specialtyDetailOnlyAdvertisesSourcedPrices() throws Exception {
        mvc.perform(get("/dac-san/mi-chu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đang cập nhật")))
                .andExpect(content().string(not(containsString("Xem nguồn giá"))))
                .andExpect(content().string(containsString("id=\"chi-tiet-san-pham\"")))
                .andExpect(content().string(containsString("Từ làng nghề về căn bếp")))
                .andExpect(content().string(containsString("href=\"/dac-san/chuyen-de/nghe-lam-mi-gao-chu\"")))
                .andExpect(content().string(containsString("Phóng sự ảnh tại Hợp tác xã Trại Lâm, Nam Dương")))
                .andExpect(content().string(containsString("href=\"/dia-diem/lang-nghe-mi-chu\"")));
        mvc.perform(get("/dac-san/khong-ton-tai")).andExpect(status().isNotFound());
    }

    @Test
    void specialtyCatalogAndDossierShowcaseRichLucNganProducts() throws Exception {
        mvc.perform(get("/dac-san"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mùa nào thức nấy trên vùng đất Lục Ngạn")))
                .andExpect(content().string(containsString("Cẩm nang chọn đặc sản làm quà &amp; bảo quản")))
                .andExpect(content().string(containsString("Hỏi đáp nhanh về Đặc sản Lục Ngạn")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chon-dac-san-lam-qua\"")));
        mvc.perform(get("/dac-san").param("nhom", "che-bien"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu-say-kho\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/ruou-men-la-kien-thanh\"")));
        mvc.perform(get("/dac-san").param("nhom", "am-thuc"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dac-san/xoi-ngu-sac-banh-trung-kien\"")));
        mvc.perform(get("/dac-san/vai-thieu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lịch mùa vụ trong năm")))
                .andExpect(content().string(containsString("Chỉ dẫn địa lý Lục Ngạn")))
                .andExpect(content().string(containsString("Bóc một quả vải thiều Lục Ngạn, bạn nhận ra điều gì?")))
                .andExpect(content().string(containsString("Bảo quản &amp; Đóng gói mang về làm quà")))
                .andExpect(content().string(containsString("Tên Lục Ngạn trên hồ sơ chỉ dẫn địa lý")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")));
        mvc.perform(get("/dac-san/mi-chu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nhìn phên phơi để hiểu nghề")));
        mvc.perform(get("/dac-san/vai-thieu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("OCOP 5 sao Quốc gia (Hồng Xuân)")));
        mvc.perform(get("/dac-san/cam-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chỉ dẫn địa lý Cam Lục Ngạn số 00144")));
        mvc.perform(get("/dac-san/mat-ong"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nhìn gần một thùng ong")));
    }

    @Test
    void specialtyTopicInformationPagesRenderFullDetailsAndCrossLinks() throws Exception {
        mvc.perform(get("/dac-san"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Các trang thông tin chuyên sâu về Đặc sản Lục Ngạn")))
                .andExpect(content().string(containsString("href=\"/dac-san/chuyen-de/lich-dac-san-bon-mua\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/chuyen-de/cam-buoi-va-trai-cay-co-mui\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/chuyen-de/nghe-lam-mi-gao-chu\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/chuyen-de/mat-ong-va-san-vat-che-bien\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/chuyen-de/am-thuc-vung-cao-va-cho-phien\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/chuyen-de/cam-nang-chon-qua-va-truy-xuat\"")));

        mvc.perform(get("/dac-san/chuyen-de"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/dac-san#chuyen-de-dac-san")));

        mvc.perform(get("/dac-san/chuyen-de/lich-dac-san-bon-mua"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lịch đặc sản bốn mùa trên vùng đất Lục Ngạn")))
                .andExpect(content().string(containsString("Theo lịch của cây, của người nuôi ong và người làm nghề")))
                .andExpect(content().string(containsString("5 gợi ý lên lịch thưởng thức đặc sản đúng mùa")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chon-dac-san-lam-qua\"")));

        mvc.perform(get("/dac-san/chuyen-de/cam-buoi-va-trai-cay-co-mui"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Thung lũng cam lòng vàng, cam ngọt và bưởi Lục Ngạn")))
                .andExpect(content().string(containsString("href=\"/dac-san/cam-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/doi-cam-buoi-tan-moc\"")));

        mvc.perform(get("/dac-san/chuyen-de/nghe-lam-mi-gao-chu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Gạo Bao Thai Hồng")))
                .andExpect(content().string(containsString("5 bước chọn mua và nấu mì Chũ chuẩn sợi dai")))
                .andExpect(content().string(containsString("href=\"/dac-san/mi-chu\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/lang-nghe-mi-chu\"")));

        mvc.perform(get("/dac-san/chuyen-de/mat-ong-va-san-vat-che-bien"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5 lưu ý chọn và bảo quản bộ quà quanh năm")))
                .andExpect(content().string(containsString("href=\"/dac-san/mat-ong\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu-say-kho\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/ruou-men-la-kien-thanh\"")));

        mvc.perform(get("/dac-san/chuyen-de/am-thuc-vung-cao-va-cho-phien"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("4 kinh nghiệm thưởng thức ẩm thực vùng cao trọn vẹn")))
                .andExpect(content().string(containsString("href=\"/dac-san/xoi-ngu-sac-banh-trung-kien\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/cho-phien-tan-son\"")));

        mvc.perform(get("/dac-san/chuyen-de/cam-nang-chon-qua-va-truy-xuat"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("6 bước kiểm tra trước khi thanh toán và đóng thùng mang về")))
                .andExpect(content().string(containsString("Hồ sơ đăng ký Chỉ dẫn địa lý số 107 tại Nhật Bản")));

        mvc.perform(get("/dac-san/chuyen-de/khong-ton-tai")).andExpect(status().isNotFound());
    }

    @Test
    void crossLinkingEcosystemConnectsSpecialtiesDestinationsAndArticles() throws Exception {
        mvc.perform(get("/bai-viet/tu-vuon-vai-den-ho-khuon-than"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Địa điểm nhắc đến trong bài viết")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("Đặc sản gắn với câu chuyện này")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/mat-ong\"")))
                .andExpect(content().string(containsString("href=\"/thu-vien?chu-de=phong-canh\"")));

        mvc.perform(get("/dac-san/vai-thieu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"#chi-tiet-san-pham\"")))
                .andExpect(content().string(containsString("href=\"#nguon-tu-lieu-san-vat\"")))
                .andExpect(content().string(containsString("id=\"nguon-tu-lieu-san-vat\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("Điểm đến khác gắn với đặc sản này")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("href=\"/tour?diem=vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("Bài viết và cẩm nang liên quan")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuan-bi-chuyen-tham-vuon-vai\"")));

        mvc.perform(get("/dac-san/cam-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dia-diem/doi-cam-buoi-tan-moc\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chon-dac-san-lam-qua\"")));

        mvc.perform(get("/dac-san/ruou-men-la-kien-thanh"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dia-diem/cho-phien-tan-son\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-cam-son\"")));

        mvc.perform(get("/dia-diem/vuon-vai-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"destination-product-nav-title\"")))
                .andExpect(content().string(containsString("Đặc sản gắn với vùng đất này")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-chin-som\"")))
                .andExpect(content().string(containsString("Bài viết và cẩm nang liên quan")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuan-bi-chuyen-tham-vuon-vai\"")));

        mvc.perform(get("/dac-san/mi-chu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dia-diem/lang-nghe-mi-chu\"")));

        mvc.perform(get("/dia-diem/lang-nghe-mi-chu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dac-san/mi-chu#chi-tiet-san-pham\"")));

        mvc.perform(get("/dia-diem/chua-am-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bài viết và cẩm nang liên quan")))
                .andExpect(content().string(containsString("href=\"/bai-viet/ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon\"")));

        mvc.perform(get("/tour/mot-buoi-ghe-vuon-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đặc sản dọc hành trình này")))
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("Bài viết và cẩm nang liên quan")))
                .andExpect(content().string(containsString("href=\"/bai-viet/chuan-bi-chuyen-tham-vuon-vai\"")));

        mvc.perform(get("/tour/mot-ngay-qua-ho-va-lang-nghe"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dac-san/vai-thieu\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/mi-chu\"")))
                .andExpect(content().string(containsString("href=\"/bai-viet/tu-vuon-vai-den-ho-khuon-than\"")));

        mvc.perform(get("/thu-vien"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/mua-vai-chin\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem\"")))
                .andExpect(content().string(containsString("href=\"/dac-san\"")));
    }

    @Test
    void anonymousVisitorsAreRedirectedToLoginForAdminPagesAndPhotoPreviews() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/mua-vai-chin/anh/1/xem")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/mua-vai-chin/chuyen-de")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/dac-san")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/dac-san/chuyen-de")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/gioi-thieu")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/dia-diem")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/dia-diem/chuyen-de")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/bai-viet/chuyen-de")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/trang-chu/chuyen-de")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/dia-diem/1/anh/1")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/tour")).andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
        mvc.perform(get("/admin/tour/1/anh/1")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/dang-ky-tham-quan/1")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/lien-he/1")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/tai-khoan")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/dac-san/1/anh")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/dac-san/anh/mi-chu")).andExpect(status().isNotFound());
        mvc.perform(get("/admin/login")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Đăng nhập quản trị")));
        mvc.perform(get("/mua-vai-chin/anh/1")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void regularUsersCannotOpenEditors() throws Exception {
        mvc.perform(get("/admin/mua-vai-chin")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/mua-vai-chin/chuyen-de")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/dac-san")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/dac-san/chuyen-de")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/gioi-thieu")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/dia-diem")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/dia-diem/chuyen-de")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/bai-viet/chuyen-de")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/trang-chu/chuyen-de")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/tour")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/dang-ky-tham-quan")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/lien-he")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/tai-khoan")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminMutationRequiresCsrf() throws Exception {
        mvc.perform(post("/admin/mua-vai-chin/noi-dung/HERO/cong-bo")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/mua-vai-chin/chuyen-de/nhip-mua-vai")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/dac-san/1/trang-thai")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/dac-san/chuyen-de/lich-dac-san-bon-mua")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/gioi-thieu/CULTURE/cong-bo")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/dia-diem/1/cong-bo")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/dia-diem/chuyen-de/ho-nuoc-va-sinh-thai")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/bai-viet/chuyen-de/lich-trinh-tu-di-mot-ngay")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/trang-chu/chuyen-de/tong-quan-vung-dat-luc-ngan")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/tour/1/cong-bo")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/dang-ky-tham-quan/1/trang-thai")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/lien-he/1/xu-ly")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/tai-khoan/1")).andExpect(status().isForbidden());
        mvc.perform(post("/lien-he")).andExpect(status().isForbidden());
    }

    @Test
    void interactiveExplorerMapAndFourSeasonsCalendarWorkInPreview() throws Exception {
        mvc.perform(get("/dia-diem"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"ban-do-kham-pha\"")))
                .andExpect(content().string(containsString("id=\"explorer-map-pins\"")))
                .andExpect(content().string(containsString("/js/destination-map.js")))
                .andExpect(content().string(containsString("leaflet")));

        mvc.perform(get("/dia-diem").param("nhom", "di-tich"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("den-ha-hong-giang")))
                .andExpect(content().string(not(containsString("ho-khuon-than"))));

        mvc.perform(get("/dia-diem/ho-khuon-than"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bản đồ vị trí địa điểm")))
                .andExpect(content().string(containsString("21.4092")))
                .andExpect(content().string(containsString("106.5618")))
                .andExpect(content().string(containsString("openstreetmap.org")))
                .andExpect(content().string(not(containsString("/dang-ky-tham-quan"))));

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lục Ngạn 4 Mùa Hương Sắc")))
                .andExpect(content().string(containsString("Mùa Xuân")))
                .andExpect(content().string(containsString("Mùa Hạ")))
                .andExpect(content().string(containsString("Mùa Thu")))
                .andExpect(content().string(containsString("Mùa Đông")))
                .andExpect(content().string(containsString("href=\"/dia-diem/doi-cam-buoi-tan-moc\"")))
                .andExpect(content().string(containsString("href=\"/dac-san/cam-luc-ngan\"")))
                .andExpect(content().string(not(containsString("/dang-ky-tham-quan"))));

        mvc.perform(get("/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lục Ngạn 4 Mùa Hương Sắc")))
                .andExpect(content().string(containsString("href=\"#panel-ha\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin#lich-mua-vai\"")))
                .andExpect(content().string(containsString("href=\"/mua-vai-chin#ghe-vuon-vai\"")))
                .andExpect(content().string(containsString("/js/four-seasons.js")));
    }

    @Test
    void standardMotionAssetsAreLoadedAcrossPublicPages() throws Exception {
        for (String path : new String[] {
                "/", "/mua-vai-chin", "/dac-san", "/dia-diem", "/bai-viet", "/thu-vien", "/gioi-thieu",
                "/trang-chu/chuyen-de/tong-quan-vung-dat-luc-ngan"
        }) {
            mvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("href=\"/css/motion.css\"")))
                    .andExpect(content().string(containsString("src=\"/js/motion.js\"")));
        }

        mvc.perform(get("/css/motion.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(".landing-cover-image img")))
                .andExpect(content().string(containsString(".destination-map-preview.is-updating")))
                .andExpect(content().string(containsString(".four-seasons-panel.is-entering")))
                .andExpect(content().string(containsString(".landing-lightbox[open]")))
                .andExpect(content().string(containsString("prefers-reduced-motion")));

        mvc.perform(get("/js/motion.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("IntersectionObserver")))
                .andExpect(content().string(containsString("data-story-image")));

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/js/vendor/three.min.js"))))
                .andExpect(content().string(not(containsString("data-threeui-gallery"))));
    }

    @Test
    void fieldHubsDistanceToolsAndExpandedReadingsRenderInDestinationsAndSpecialties() throws Exception {
        mvc.perform(get("/dia-diem"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-map-origin-chu")))
                .andExpect(content().string(containsString("data-map-locate")))
                .andExpect(content().string(containsString("id=\"dau-moi-thuc-dia\"")))
                .andExpect(content().string(containsString("Hợp tác xã Mì gạo Chũ Trại Lâm")));

        mvc.perform(get("/dia-diem/vuon-vai-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"goi-y-thoi-tiet-khung-gio\"")))
                .andExpect(content().string(containsString("Nhịp thời tiết &amp; Khung giờ trải nghiệm trong ngày")))
                .andExpect(content().string(containsString("id=\"diem-dung-ve-tinh\"")))
                .andExpect(content().string(containsString("Vùng vải chín sớm U Hồng &amp; Thanh Hà thôn Trại Thập")))
                .andExpect(content().string(containsString("data-map-origin-chu")));

        mvc.perform(get("/dac-san"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"kham-pha-san-vat\"")))
                .andExpect(content().string(containsString("reading-pick-chapter-chip")))
                .andExpect(content().string(containsString("Vì sao người Nùng ở Kiên Thành gọi là men lá?")))
                .andExpect(content().string(containsString("id=\"vung-nguyen-lieu-htx\"")))
                .andExpect(content().string(containsString("Nhà vườn cây có múi thôn Xẻ Cũ")));

        mvc.perform(get("/dac-san/mi-chu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"co-so-va-vung-nguyen-lieu\"")))
                .andExpect(content().string(containsString("Hợp tác xã Mì gạo Chũ Trại Lâm")))
                .andExpect(content().string(containsString("specialty-price-note")));
    }

    @Test
    void destinationFiltersVietnameseSearchPinCardSyncAndMapFallbackWorkTogether() throws Exception {
        mvc.perform(get("/dia-diem"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-map-cards-scope")))
                .andExpect(content().string(containsString("data-destination-slug=\"ho-khuon-than\"")))
                .andExpect(content().string(containsString("data-map-card-select=\"ho-khuon-than\"")))
                .andExpect(content().string(containsString("data-map-select=\"ho-khuon-than\"")))
                .andExpect(content().string(containsString("aria-controls=\"explorer-map-preview\"")))
                .andExpect(content().string(containsString("Xem hồ sơ chi tiết")));

        mvc.perform(get("/dia-diem").param("nhom", "vuon-cay"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nhóm: Vườn cây")))
                .andExpect(content().string(containsString("data-map-select=\"vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("data-map-card-select=\"vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("data-map-select=\"doi-cam-buoi-tan-moc\"")))
                .andExpect(content().string(containsString("data-map-select=\"sinh-thai-bau-tien\"")))
                .andExpect(content().string(not(containsString("data-map-select=\"ho-khuon-than\""))))
                .andExpect(content().string(not(containsString("data-map-card-select=\"den-ha-hong-giang\""))));

        for (String query : new String[] { "Hồ Khuôn Thần", "ho khuon than" }) {
            mvc.perform(get("/dia-diem").param("q", query))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("1 địa điểm phù hợp")))
                    .andExpect(content().string(containsString("data-map-select=\"ho-khuon-than\"")))
                    .andExpect(content().string(containsString("data-map-card-select=\"ho-khuon-than\"")))
                    .andExpect(content().string(containsString("\"slug\":\"ho-khuon-than\"")))
                    .andExpect(content().string(not(containsString("\"slug\":\"ho-cam-son\""))));
        }

        for (String query : new String[] { "Đền Hả", "den ha" }) {
            mvc.perform(get("/dia-diem").param("q", query))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("data-map-select=\"den-ha-hong-giang\"")))
                    .andExpect(content().string(containsString("\"slug\":\"den-ha-hong-giang\"")))
                    .andExpect(content().string(not(containsString("\"slug\":\"ho-khuon-than\""))));
        }

        mvc.perform(get("/js/destination-map.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-map-card-select")))
                .andExpect(content().string(containsString("tileerror")))
                .andExpect(content().string(containsString("ArrowRight")))
                .andExpect(content().string(containsString("renderSvgFallback")));

        mvc.perform(get("/css/destinations.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("grid-template-areas")))
                .andExpect(content().string(containsString(".destination-card.is-selected")));
    }

    @Test
    void aboutGuideAndGalleryCrossLinkByThemeWithAccessibleLightboxAndVariantSupport() throws Exception {
        mvc.perform(get("/gioi-thieu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dia-diem/ho-khuon-than\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/lang-nghe-mi-chu\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/thu-vien?chu-de=phong-canh\"")))
                .andExpect(content().string(containsString("href=\"/thu-vien?chu-de=mua-vai\"")))
                .andExpect(content().string(containsString("data-gallery-group=\"gioi-thieu\"")))
                .andExpect(content().string(containsString("data-gallery-source-url=")))
                .andExpect(content().string(containsString("data-gallery-dialog")))
                .andExpect(content().string(containsString("src=\"/js/gallery.js\"")));

        mvc.perform(get("/bai-viet/mot-buoi-theo-nhip-thu-hoach-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"bo-anh-cung-chu-de\"")))
                .andExpect(content().string(containsString("href=\"/thu-vien?chu-de=mua-vai\"")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("data-gallery-group=\"mua-vai\"")))
                .andExpect(content().string(containsString("data-gallery-full-src=\"/images/")))
                .andExpect(content().string(containsString("data-gallery-credit=\"Nguyễn Hữu Thông · Cổng Thông tin Du lịch Bắc Ninh\"")))
                .andExpect(content().string(containsString("data-gallery-dialog")))
                .andExpect(content().string(containsString("src=\"/js/gallery.js\"")));

        mvc.perform(get("/thu-vien").param("chu-de", "mua-vai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chủ đề: Mùa vải chín")))
                .andExpect(content().string(containsString("data-gallery-group=\"mua-vai\"")))
                .andExpect(content().string(not(containsString("data-gallery-group=\"phong-canh\""))))
                .andExpect(content().string(containsString("data-gallery-title=\"Vườn vải vào mùa\"")))
                .andExpect(content().string(containsString("data-gallery-credit=\"Nguyễn Hữu Thông · Cổng Thông tin Du lịch Bắc Ninh\"")))
                .andExpect(content().string(containsString("Bài viết cùng chủ đề")))
                .andExpect(content().string(containsString("href=\"/bai-viet/mot-buoi-theo-nhip-thu-hoach-vai\"")))
                .andExpect(content().string(containsString("Địa điểm gắn với bộ ảnh này")))
                .andExpect(content().string(containsString("href=\"/dia-diem/vuon-vai-luc-ngan\"")))
                .andExpect(content().string(containsString("href=\"/css/destinations.css\"")));

        mvc.perform(get("/js/gallery.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("galleryFullSrc")))
                .andExpect(content().string(containsString("data-gallery-source")))
                .andExpect(content().string(containsString("ArrowLeft")))
                .andExpect(content().string(containsString("Home")))
                .andExpect(content().string(containsString("opener.focus")))
                .andExpect(content().string(containsString("prefers-reduced-motion: reduce")));

        mvc.perform(get("/css/gallery.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(".gallery-caption-meta")))
                .andExpect(content().string(containsString("prefers-reduced-motion: reduce")));
    }

    @Test
    void destinationToTourToPrefilledBookingAndAdminFieldHubsSecurityWork() throws Exception {
        mvc.perform(get("/dia-diem/vuon-vai-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/tour?diem=vuon-vai-luc-ngan\"")));

        mvc.perform(get("/tour").param("diem", "vuon-vai-luc-ngan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lịch trình qua Vườn vải Lục Ngạn")))
                .andExpect(content().string(containsString("Điểm dừng: Vườn vải Lục Ngạn")))
                .andExpect(content().string(containsString("href=\"/tour/mot-buoi-ghe-vuon-vai\"")));

        mvc.perform(get("/dang-ky-tham-quan")
                        .param("tour", "mot-ngay-qua-ho-va-lang-nghe")
                        .param("ngay", "2027-06-12")
                        .param("soNguoi", "4"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tour đã chọn")))
                .andExpect(content().string(containsString("Một ngày qua hồ và làng nghề")))
                .andExpect(content().string(containsString("href=\"/tour/mot-ngay-qua-ho-va-lang-nghe\"")))
                .andExpect(content().string(containsString("value=\"2027-06-12\"")))
                .andExpect(content().string(containsString("value=\"4\"")));

        mvc.perform(get("/lien-he"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/dang-ky-tham-quan\"")));

        mvc.perform(get("/admin/htx"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/admin/login")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void regularUserCannotOpenFieldHubsAdmin() throws Exception {
        mvc.perform(get("/admin/htx")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminFieldHubsShowsSqlSetupInPreviewAndRequiresCsrfOnMutation() throws Exception {
        mvc.perform(get("/admin/htx"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("30_field_hubs_and_cooperatives.sql")))
                .andExpect(content().string(containsString("HTX &amp; Vùng nguyên liệu")));
        mvc.perform(post("/admin/htx/1/trang-thai").param("target", "DRAFT"))
                .andExpect(status().isForbidden());
    }
}
