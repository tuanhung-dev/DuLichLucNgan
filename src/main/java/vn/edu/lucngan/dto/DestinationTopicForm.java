package vn.edu.lucngan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.edu.lucngan.entity.PublicationStatus;

/**
 * Admin edit form for a destination topic information page.
 */
public record DestinationTopicForm(
        @NotBlank(message = "Hãy nhập nhãn chuyên đề.")
        @Size(max = 120, message = "Nhãn chuyên đề tối đa 120 ký tự.") String eyebrow,
        @NotBlank(message = "Hãy nhập tiêu đề trang thông tin.")
        @Size(max = 180, message = "Tiêu đề tối đa 180 ký tự.") String title,
        @NotBlank(message = "Hãy nhập mô tả dẫn nhập.")
        @Size(max = 500, message = "Mô tả dẫn nhập tối đa 500 ký tự.") String subtitle,
        @Size(max = 1200, message = "Thông số nhanh tối đa 1.200 ký tự.") String keyFacts,
        @NotBlank(message = "Hãy nhập tiêu đề phần phân tích chi tiết.")
        @Size(max = 180, message = "Tiêu đề phân tích tối đa 180 ký tự.") String deepDiveTitle,
        @NotBlank(message = "Hãy nhập nội dung phân tích chi tiết.")
        @Size(max = 8000, message = "Nội dung phân tích tối đa 8.000 ký tự.") String deepDiveBody,
        @NotBlank(message = "Hãy nhập tiêu đề bảng kiểm.")
        @Size(max = 180, message = "Tiêu đề bảng kiểm tối đa 180 ký tự.") String checklistTitle,
        @NotBlank(message = "Hãy nhập các mục bảng kiểm.")
        @Size(max = 2000, message = "Bảng kiểm tối đa 2.000 ký tự.") String checklistItems,
        @Size(max = 300, message = "Danh sách địa điểm tối đa 300 ký tự.") String linkedDestinations,
        @Size(max = 300, message = "Danh sách đặc sản tối đa 300 ký tự.") String linkedSpecialties,
        @Size(max = 400, message = "Danh sách bài viết tối đa 400 ký tự.") String linkedArticles,
        @NotNull(message = "Hãy chọn trạng thái công bố.") PublicationStatus status
) {
    public static DestinationTopicForm from(DestinationTopicPage page) {
        return new DestinationTopicForm(
                page.eyebrow(),
                page.title(),
                page.subtitle(),
                TopicContentSupport.nullToEmpty(page.keyFacts()),
                page.deepDiveTitle(),
                page.deepDiveBody(),
                page.checklistTitle(),
                page.checklistItems(),
                TopicContentSupport.nullToEmpty(page.linkedDestinations()),
                TopicContentSupport.nullToEmpty(page.linkedSpecialties()),
                TopicContentSupport.nullToEmpty(page.linkedArticles()),
                page.status()
        );
    }
}
