package cubas.villanueva.ruby.hct.model;

import jakarta.validation.constraints.*;

/**
 * JSON que se envía para matricular o editar una matrícula.
 * No es una tabla: se usan DNI y código de promotor porque son fáciles de escribir.
 */
public record RegistroRequest(
        @NotBlank(message = "El DNI es obligatorio") String dni,
        @NotBlank(message = "El código de destinatario es obligatorio") String codigoPromotor,
        @NotNull(message = "La sede es obligatoria") Long sedeId,
        @NotBlank @Pattern(regexp = "\\d{4}-(I|II)", message = "Periodo como 2026-I o 2026-II") String periodo) {
}
