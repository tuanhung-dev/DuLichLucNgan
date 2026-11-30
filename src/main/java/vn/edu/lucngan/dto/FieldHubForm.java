package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.edu.lucngan.entity.PublicationStatus;

public class FieldHubForm {
    @Size(max = 100, message = "Đường dẫn tối đa 100 ký tự.")
    private String slug = "";

    @NotBlank(message = "Nhập tên hợp tác xã hoặc vùng nguyên liệu.")
    @Size(max = 200, message = "Tên tối đa 200 ký tự.")
    private String name = "";

    @NotBlank(message = "Nhập nhãn vai trò (ví dụ: HTX Làng nghề & OCOP).")
    @Size(max = 100, message = "Nhãn vai trò tối đa 100 ký tự.")
    private String roleBadge = "";

    @NotBlank(message = "Nhập địa chỉ thôn/xã.")
    @Size(max = 220, message = "Địa chỉ tối đa 220 ký tự.")
    private String location = "";

    @NotBlank(message = "Nhập đặc điểm nổi bật của cơ sở hoặc vùng trồng.")
    @Size(max = 1000, message = "Đặc điểm nổi bật tối đa 1000 ký tự.")
    private String highlight = "";

    @NotBlank(message = "Nhập lưu ý thực tế cho khách tham quan và chọn mua.")
    @Size(max = 1000, message = "Lưu ý tham quan tối đa 1000 ký tự.")
    private String visitorGuide = "";

    @Size(max = 300, message = "Danh sách slug địa điểm tối đa 300 ký tự.")
    private String destinationSlugs = "";

    @Size(max = 300, message = "Danh sách slug đặc sản tối đa 300 ký tự.")
    private String specialtySlugs = "";

    @Size(max = 240, message = "Tên nguồn tư liệu tối đa 240 ký tự.")
    private String sourceLabel = "";

    @Size(max = 1500, message = "URL nguồn tư liệu tối đa 1500 ký tự.")
    private String sourceUrl = "";

    @Min(value = 0, message = "Thứ tự hiển thị phải từ 0 trở lên.")
    @Max(value = 10000, message = "Thứ tự hiển thị tối đa 10000.")
    private int sortOrder = 50;

    @NotNull(message = "Chọn trạng thái hiển thị.")
    private PublicationStatus status = PublicationStatus.DRAFT;

    public static FieldHubForm empty() {
        return new FieldHubForm();
    }

    public static FieldHubForm from(ManagedFieldHub record) {
        var form = new FieldHubForm();
        var hub = record.hub();
        form.slug = hub.slug();
        form.name = hub.name();
        form.roleBadge = hub.roleBadge();
        form.location = hub.location();
        form.highlight = hub.highlight();
        form.visitorGuide = hub.visitorGuide();
        form.destinationSlugs = record.destinationSlugText();
        form.specialtySlugs = record.specialtySlugText();
        form.sourceLabel = hub.sourceLabel() == null ? "" : hub.sourceLabel();
        form.sourceUrl = hub.sourceUrl() == null ? "" : hub.sourceUrl();
        form.sortOrder = record.sortOrder();
        form.status = record.status();
        return form;
    }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug == null ? "" : slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? "" : name; }
    public String getRoleBadge() { return roleBadge; }
    public void setRoleBadge(String roleBadge) { this.roleBadge = roleBadge == null ? "" : roleBadge; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location == null ? "" : location; }
    public String getHighlight() { return highlight; }
    public void setHighlight(String highlight) { this.highlight = highlight == null ? "" : highlight; }
    public String getVisitorGuide() { return visitorGuide; }
    public void setVisitorGuide(String visitorGuide) { this.visitorGuide = visitorGuide == null ? "" : visitorGuide; }
    public String getDestinationSlugs() { return destinationSlugs; }
    public void setDestinationSlugs(String destinationSlugs) { this.destinationSlugs = destinationSlugs == null ? "" : destinationSlugs; }
    public String getSpecialtySlugs() { return specialtySlugs; }
    public void setSpecialtySlugs(String specialtySlugs) { this.specialtySlugs = specialtySlugs == null ? "" : specialtySlugs; }
    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel == null ? "" : sourceLabel; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl == null ? "" : sourceUrl; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public PublicationStatus getStatus() { return status; }
    public void setStatus(PublicationStatus status) { this.status = status == null ? PublicationStatus.DRAFT : status; }
}
