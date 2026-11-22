package vn.edu.lucngan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import vn.edu.lucngan.dto.EditorialEntry.Content;

public class EditorialForm {
    @NotBlank(message = "Nhập tiêu đề.")
    @Size(max = 160, message = "Tiêu đề tối đa 160 ký tự.")
    private String title = "";
    @Size(max = 140, message = "Đường dẫn tối đa 140 ký tự.")
    private String slug = "";
    @NotBlank(message = "Chọn chủ đề.")
    private String topic = "";
    @NotBlank(message = "Nhập mô tả.")
    @Size(max = 450, message = "Mô tả tối đa 450 ký tự.")
    private String summary = "";
    @Size(max = 10000, message = "Nội dung tối đa 10.000 ký tự.")
    private String body = "";
    @NotBlank(message = "Nhập mô tả ảnh cho người dùng trình đọc màn hình.")
    @Size(max = 200, message = "Mô tả ảnh tối đa 200 ký tự.")
    private String imageAlt = "";
    @Size(max = 200, message = "Nguồn ảnh tối đa 200 ký tự.")
    private String imageCredit = "";
    private boolean featured;
    @Min(value = 0, message = "Thứ tự từ 0 đến 9999.")
    @Max(value = 9999, message = "Thứ tự từ 0 đến 9999.")
    private int position;
    @Size(max = 300, message = "Danh sách slug địa điểm tối đa 300 ký tự.")
    private String linkedDestinations = "";
    @Size(max = 300, message = "Danh sách slug đặc sản tối đa 300 ký tự.")
    private String linkedSpecialties = "";
    @Size(max = 240, message = "Tiêu đề nguồn tham khảo tối đa 240 ký tự.")
    private String sourceTitle = "";
    @Size(max = 1500, message = "URL nguồn tham khảo tối đa 1.500 ký tự.")
    private String sourceUrl = "";

    public static EditorialForm from(Content copy) {
        var form = new EditorialForm();
        form.setTitle(copy.title());
        form.setTopic(copy.topic().key());
        form.setSummary(copy.summary());
        form.setBody(copy.body());
        form.setImageAlt(copy.imageAlt());
        form.setImageCredit(copy.imageCredit());
        form.setFeatured(copy.featured());
        form.setPosition(copy.position());
        form.setLinkedDestinations(copy.linkedDestinations() == null ? "" : copy.linkedDestinations());
        form.setLinkedSpecialties(copy.linkedSpecialties() == null ? "" : copy.linkedSpecialties());
        form.setSourceTitle(copy.sourceTitle() == null ? "" : copy.sourceTitle());
        form.setSourceUrl(copy.sourceUrl() == null ? "" : copy.sourceUrl());
        return form;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }
    public String getImageCredit() { return imageCredit; }
    public void setImageCredit(String imageCredit) { this.imageCredit = imageCredit; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public String getLinkedDestinations() { return linkedDestinations; }
    public void setLinkedDestinations(String linkedDestinations) { this.linkedDestinations = linkedDestinations; }
    public String getLinkedSpecialties() { return linkedSpecialties; }
    public void setLinkedSpecialties(String linkedSpecialties) { this.linkedSpecialties = linkedSpecialties; }
    public String getSourceTitle() { return sourceTitle; }
    public void setSourceTitle(String sourceTitle) { this.sourceTitle = sourceTitle; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
}
