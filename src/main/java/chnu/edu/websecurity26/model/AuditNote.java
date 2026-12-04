package chnu.edu.websecurity26.model;

import java.time.LocalDateTime;

/**
 * The audit notes of a single row, as they are returned to the client.
 */
public record AuditNote(
        Long id,
        String name,
        String createdBy,
        LocalDateTime createdDate,
        String lastModifiedBy,
        LocalDateTime lastModifiedDate,
        Long version) {

    public static AuditNote of(Item item) {
        return new AuditNote(
                item.getId(),
                item.getName(),
                item.getCreatedBy(),
                item.getCreatedDate(),
                item.getLastModifiedBy(),
                item.getLastModifiedDate(),
                item.getVersion());
    }
}
