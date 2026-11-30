package vn.edu.lucngan.service;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.repository.AdminAuditRepository;

@Service
public class AdminAuditService {
    private final AdminAuditRepository repository;

    public AdminAuditService(AdminAuditRepository repository) {
        this.repository = repository;
    }

    public boolean available() {
        return repository.available();
    }

    public void record(Long actorId, String actorEmail, String actorRole, String actionType, String targetType,
                       Long targetId, String targetCode, String summary, String detailNote) {
        repository.append(actorId, actorEmail, actorRole, actionType, targetType, targetId, targetCode, summary, detailNote);
    }

    public void recordSystem(String actionType, String targetType, Long targetId, String targetCode,
                             String summary, String detailNote) {
        repository.append(null, "SYSTEM", "SYSTEM", actionType, targetType, targetId, targetCode, summary, detailNote);
    }

    public CatalogPage<AdminAuditRepository.AuditEntry> search(String query, String actionType,
                                                               LocalDate from, LocalDate to, int page) {
        return repository.search(query, actionType, from, to, page, 20);
    }
}
