package vn.edu.lucngan.dto;

public record SeasonPhoto(long id, String assetName, String contentType, String caption,
                          String altText, String sourceUrl, int sortOrder, String status,
                          boolean uploaded, boolean cover, boolean illustration) {
    public String publicUrl() {
        if (uploaded) {
            return "/mua-vai-chin/anh/" + id;
        }
        return "/images/" + (assetName != null && assetName.matches("[a-z0-9-]{1,100}\\.webp")
                ? assetName : "vuon-vai.webp");
    }

    public String adminUrl() {
        return uploaded ? "/admin/mua-vai-chin/anh/" + id + "/xem" : publicUrl();
    }

    public String sourceLink() {
        return SeasonSchedule.isHttpsSource(sourceUrl) ? sourceUrl : null;
    }
}
