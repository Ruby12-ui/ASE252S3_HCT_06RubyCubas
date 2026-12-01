package cubas.villanueva.ruby.hct.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/** Tabla promotor: vendedor que capta alumnos (se identifica por su código). */
@Entity
@Table(name = "remitente")
@Getter @Setter
public class Remitente extends Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    private String codigo;
    private String nombre;
}
