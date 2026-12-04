package hct.cubas.villanueva.ruby.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Tabla "record" del diagrama (se llama Registro para no chocar con java.lang.Record). */
@Entity
@Table(name = "record")
@Getter @Setter @NoArgsConstructor
public class Registro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Integer recordId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "addressee_id")
    private Addressee addressee;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sender_id")
    private Sender sender;

    @Column(name = "restored_at")
    private LocalDateTime restoredAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Eliminación lógica: si tiene fecha, el registro está "eliminado". */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
