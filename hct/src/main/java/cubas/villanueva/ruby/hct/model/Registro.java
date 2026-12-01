package cubas.villanueva.ruby.hct.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/** Tabla matrícula: une estudiante, carrera, promotor, sede y periodo. */
@Entity
@Table(name = "Registro")
@Getter @Setter
public class Registro extends Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "destinatario_id")
    private Destinatario destinatario;


    @ManyToOne(optional = false) @JoinColumn(name = "remitente_id")
    private Remitente remitente;



}
