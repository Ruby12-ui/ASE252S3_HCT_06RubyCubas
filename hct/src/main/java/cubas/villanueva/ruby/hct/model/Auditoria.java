package cubas.villanueva.ruby.hct.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * Campos de fechas que heredan todas las tablas.
 * @MappedSuperclass: no crea una tabla propia, solo comparte sus columnas.
 */
@MappedSuperclass
@Getter @Setter
public abstract class Auditoria {

    @Column(name = "created_at", nullable = false, updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime deletedAt;

    @Column(name = "restored_at")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime restoredAt;

    /** Se ejecuta solo, antes de insertar: pone la fecha de creación. */
    @PrePersist
    void alCrear() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    /** Se ejecuta solo, antes de modificar: actualiza la fecha de cambio. */
    @PreUpdate
    void alActualizar() {
        updatedAt = LocalDateTime.now();
    }
}
