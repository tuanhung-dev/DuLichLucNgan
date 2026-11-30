package vn.edu.lucngan.service;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.ContactForm;
import vn.edu.lucngan.dto.ContactInfo;
import vn.edu.lucngan.dto.ContactMessage;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.repository.ContactRepository;
import vn.edu.lucngan.repository.SiteContentDraftRepository;

@Service
public class ContactService {
    private static final List<String> KEYS =
            List.of("CONTACT_ADDRESS", "CONTACT_PHONE", "CONTACT_EMAIL", "CONTACT_FACEBOOK", "CONTACT_ZALO");
    private final ContactRepository contacts;
    private final SiteContentService contents;
    private final SiteContentDraftRepository editor;
    private final AdminAccountService accounts;

    public ContactService(ContactRepository contacts, SiteContentService contents, SiteContentDraftRepository editor,
                          AdminAccountService accounts) {
        this.contacts = contacts;
        this.contents = contents;
        this.editor = editor;
        this.accounts = accounts;
    }

    public boolean available() { return contacts.available(); }
    public boolean adminAvailable() { return true; }
    public boolean databaseReady() { return contacts.databaseReady(); }
    public boolean settingsAvailable() { return editor.available(); }

    public ContactInfo info() {
        var data = contents.findPublished(KEYS);
        return new ContactInfo(value(data, "CONTACT_ADDRESS"), value(data, "CONTACT_PHONE"), value(data, "CONTACT_EMAIL"),
                safeSocial(value(data, "CONTACT_FACEBOOK"), "facebook.com"),
                safeSocial(value(data, "CONTACT_ZALO"), "zalo.me"));
    }

    public void submit(ContactForm form) {
        contacts.receive(form, phone(form.phone()));
    }

    @Transactional
    public void saveInfo(ContactInfo form, String operator) {
        accounts.requireActiveStaffId(operator);
        phone(form.phone());
        String facebook = checkedSocial(form.facebook(), "facebook.com", "facebook", "Facebook");
        String zalo = checkedSocial(form.zalo(), "zalo.me", "zalo", "Zalo");
        editor.publish("CONTACT_ADDRESS", new PageContent("Địa chỉ", form.address()));
        editor.publish("CONTACT_PHONE", new PageContent("Điện thoại", form.phone()));
        editor.publish("CONTACT_EMAIL", new PageContent("Email", form.email()));
        editor.publish("CONTACT_FACEBOOK", new PageContent("Facebook", facebook));
        editor.publish("CONTACT_ZALO", new PageContent("Zalo", zalo));
    }

    public CatalogPage<ContactMessage> inbox(String view, ContactMessage.Source source, String query, int page) {
        return contacts.inbox(view, source, SpecialtyCatalog.normalize(query), page, 12);
    }

    public Optional<ContactMessage> find(long id) {
        return contacts.find(id);
    }

    @Transactional
    public boolean process(long id, String operator, ContactMessage.Source source) {
        return contacts.process(id, accounts.requireActiveStaffId(operator), source);
    }

    @Transactional
    public boolean archive(long id, String operator, ContactMessage.Source source) {
        return contacts.archive(id, accounts.requireActiveStaffId(operator), source);
    }

    public static String view(String input) {
        return "processed".equals(input) || "archived".equals(input) ? input : "new";
    }

    private static String value(Map<String, PageContent> data, String key) {
        var item = data.get(key);
        return item == null ? "" : item.description().strip();
    }

    private static String checkedSocial(String url, String domain, String field, String label) {
        var checked = safeSocial(url, domain);
        if (!url.isEmpty() && checked.isEmpty()) {
            throw new InvalidField(field, "Nhập đường dẫn HTTPS đến " + label + " hợp lệ.");
        }
        return checked;
    }

    private static String safeSocial(String url, String domain) {
        if (Specialty.httpsUrl(url) == null) {
            return "";
        }
        var uri = URI.create(url);
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return (host.equals(domain) || host.endsWith("." + domain))
                && (uri.getPort() == -1 || uri.getPort() == 443) ? url : "";
    }

    private static String phone(String input) {
        if (input.isEmpty()) {
            return null;
        }
        var digits = input.replaceAll("[^0-9]", "");
        if (!input.matches("\\+?[0-9(). -]+") || digits.length() < 8 || digits.length() > 15) {
            throw new InvalidField("phone", "Nhập số điện thoại từ 8 đến 15 chữ số, có thể dùng dấu + ở đầu.");
        }
        return input.startsWith("+") ? "+" + digits : digits;
    }

    public static final class InvalidField extends IllegalArgumentException {
        private final String field;

        InvalidField(String field, String message) {
            super(message);
            this.field = field;
        }

        public String field() { return field; }
    }
}
