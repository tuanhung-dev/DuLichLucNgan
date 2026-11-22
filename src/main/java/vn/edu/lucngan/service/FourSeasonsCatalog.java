package vn.edu.lucngan.service;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.FourSeason;
import vn.edu.lucngan.dto.FourSeason.LinkItem;

@Service
public class FourSeasonsCatalog {
    private static final List<SeasonSeed> SEEDS = List.of(
            new SeasonSeed(
                    "xuan",
                    "Mùa Xuân",
                    "Tháng 1 – Tháng 4",
                    Set.of(1, 2, 3, 4),
                    "Hoa vải nở trắng đồi, lễ hội đầu xuân & mật ong tinh khiết",
                    "Đầu năm là mùa lễ hội văn hóa đậm đà bản sắc của các dân tộc Lục Ngạn cùng thời điểm hàng chục nghìn hecta vải thiều, nhãn đồng loạt bung hoa trắng muốt.",
                    List.of(
                            "Trẩy hội Đền Hả (mùng 8 tháng Giêng) và hành hương Chùa Am Vãi, chợ Âm Dương (đêm mùng 1/3 âm lịch).",
                            "Nghe làn điệu hát Sli, Sloong hao, Soọng Cô tại Chợ phiên vùng cao Tân Sơn.",
                            "Ngắm triền đồi hoa vải nở rộ tháng 3 và tìm hiểu mùa quay mật ong hoa vải tinh khiết."
                    ),
                    List.of("den-ha-hong-giang", "chua-am-vai", "cho-phien-tan-son"),
                    List.of("mat-ong", "xoi-ngu-sac-banh-trung-kien", "mi-chu"),
                    "/dia-diem?nhom=di-tich",
                    "Khám phá di tích & văn hóa",
                    false
            ),
            new SeasonSeed(
                    "ha",
                    "Mùa Hạ",
                    "Tháng 5 – Tháng 7",
                    Set.of(5, 6, 7),
                    "Cao điểm mùa vải chín đỏ rực đồi & giải nhiệt hồ xanh",
                    "Mùa rực rỡ nhất năm của Lục Ngạn: từ vải chín sớm tháng 5 đến chính vụ vải thiều tháng 6–7, kết hợp dã ngoại mát lành bên hồ Khuôn Thần và hồ Cấm Sơn.",
                    List.of(
                            "Trải nghiệm tự tay hái và thưởng thức vải chín sớm (U Hồng, Thanh Hà) từ tháng 5 đến vải thiều chính vụ tháng 6–7.",
                            "Dạo vườn đồi Hồng Giang, Giáp Sơn, Quý Sơn rực đỏ sắc quả từ chân đồi lên tới đỉnh.",
                            "Đi thuyền dạo mát trên mặt hồ Khuôn Thần và hồ Cấm Sơn giữa nắng hè."
                    ),
                    List.of("vuon-vai-luc-ngan", "ho-khuon-than", "ho-cam-son"),
                    List.of("vai-chin-som", "vai-thieu", "vai-thieu-say-kho"),
                    "/mua-vai-chin",
                    "Xem trang Mùa vải chín",
                    true
            ),
            new SeasonSeed(
                    "thu",
                    "Mùa Thu",
                    "Tháng 8 – Tháng 10",
                    Set.of(8, 9, 10),
                    "Nắng thu hanh vàng phơi mì gạo Chũ & cắm trại rừng thông",
                    "Khi tiết trời dịu mát, nắng hanh vàng trải khắp làng nghề mì Chũ Thủ Dương, đồng thời mở đầu vụ bưởi ngọt và những buổi dã ngoại yên ả ven hồ.",
                    List.of(
                            "Tham quan con đường hàng nghìn phên mì gạo trắng muốt phơi nắng tại làng nghề Thủ Dương.",
                            "Cắm trại, đi bộ dưới tán rừng thông ven hồ Khuôn Thần trong sương sớm mùa thu.",
                            "Thưởng thức những trái bưởi ngọt, bưởi da xanh đầu vụ tại vùng đồi Quý Sơn, Thanh Hải."
                    ),
                    List.of("lang-nghe-mi-chu", "ho-khuon-than", "sinh-thai-bau-tien"),
                    List.of("mi-chu", "buoi-ngot-luc-ngan", "vai-thieu-say-kho"),
                    "/dia-diem?nhom=lang-nghe",
                    "Ghé thăm làng nghề & hồ xanh",
                    false
            ),
            new SeasonSeed(
                    "dong",
                    "Mùa Đông",
                    "Tháng 11 – Tháng 1",
                    Set.of(11, 12),
                    "Thung lũng cam lòng vàng, bưởi ngọt & ẩm thực vùng cao",
                    "Cuối năm Lục Ngạn khoác áo vàng rực rỡ của cam lòng vàng, cam đường Canh và bưởi ngọt – mùa sắm quà Tết và thưởng thức hương vị men lá Kiên Thành ấm nồng.",
                    List.of(
                            "Dạo vườn cam lòng vàng, cam ngọt trĩu quả tại thung lũng Tân Mộc – Quý Sơn – Trù Hựu.",
                            "Chọn cam, bưởi tươi, mì Chũ và vải sấy khô làm quà biếu dịp cuối năm.",
                            "Khám phá ẩm thực vùng cao và nghề nấu rượu men lá truyền thống xã Kiên Thành."
                    ),
                    List.of("doi-cam-buoi-tan-moc", "cho-phien-tan-son", "sinh-thai-bau-tien"),
                    List.of("cam-luc-ngan", "buoi-ngot-luc-ngan", "ruou-men-la-kien-thanh"),
                    "/dia-diem?nhom=vuon-cay",
                    "Xem thung lũng cam & vườn cây",
                    false
            )
    );

    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final SiteContentService content;
    private final SeasonVisitService visits;

    public FourSeasonsCatalog(DestinationCatalog destinations, SpecialtyCatalog specialties,
                              SiteContentService content, SeasonVisitService visits) {
        this.destinations = destinations;
        this.specialties = specialties;
        this.content = content;
        this.visits = visits;
    }

    public List<FourSeason> seasons() {
        int currentMonth = visits.today().getMonthValue();
        boolean seasonPageReady = content.findPublished("SEASON").isPresent();
        boolean specialtiesReady = content.findPublished("SPECIALTIES").isPresent();

        return SEEDS.stream().map(seed -> {
            List<LinkItem> places = seed.placeSlugs().stream()
                    .flatMap(slug -> destinations.detail(slug).stream())
                    .map(detail -> new LinkItem(detail.place().content().title(), "/dia-diem/" + detail.place().slug()))
                    .toList();
            List<LinkItem> products = specialtiesReady
                    ? seed.specialtySlugs().stream()
                            .flatMap(slug -> specialties.find(slug).stream())
                            .map(item -> new LinkItem(item.title(), "/dac-san/" + item.slug()))
                            .toList()
                    : List.of();
            String actionPath = seed.usesSeasonPage() && !seasonPageReady ? "/dia-diem?nhom=vuon-cay" : seed.primaryPath();
            String actionLabel = seed.usesSeasonPage() && !seasonPageReady ? "Xem vùng vườn vải chín" : seed.primaryLabel();
            return new FourSeason(
                    seed.id(), seed.name(), seed.monthsLabel(), seed.headline(), seed.summary(),
                    seed.highlights(), places, products, actionPath, actionLabel,
                    seed.activeMonths().contains(currentMonth)
            );
        }).toList();
    }

    private record SeasonSeed(
            String id,
            String name,
            String monthsLabel,
            Set<Integer> activeMonths,
            String headline,
            String summary,
            List<String> highlights,
            List<String> placeSlugs,
            List<String> specialtySlugs,
            String primaryPath,
            String primaryLabel,
            boolean usesSeasonPage
    ) {}
}
