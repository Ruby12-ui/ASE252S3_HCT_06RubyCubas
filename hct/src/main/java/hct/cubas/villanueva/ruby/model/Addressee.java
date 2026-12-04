package hct.cubas.villanueva.ruby.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "addressee")
@Getter @Setter @NoArgsConstructor
public class Addressee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "code_id")
    private Integer codeId;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "document_type", length = 50)
    private String documentType;

    // Se guarda como texto de 8 dígitos para no perder ceros a la izquierda
    @Column(name = "document_number", length = 8)
    private String documentNumber;

    @Column(length = 9)
    private String phone;

    @Column(length = 100)
    private String gmail;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "restored_at")
    private LocalDateTime restoredAt;
}
