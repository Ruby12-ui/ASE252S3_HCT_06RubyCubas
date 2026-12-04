package hct.cubas.villanueva.ruby.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Objeto que viaja entre el frontend Angular y la API (agrupa sender + addressee + record + shipment). */
@Getter @Setter
public class EnvioDto {
    private Integer recordId;

    @Valid @NotNull(message = "El remitente es obligatorio")
    private SenderData sender;

    @Valid @NotNull(message = "El destinatario es obligatorio")
    private AddresseeData addressee;

    @Valid @NotNull(message = "Los datos del paquete son obligatorios")
    private ShipmentData shipment;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private LocalDateTime restoredAt;

    @Getter @Setter
    public static class SenderData {
        @NotBlank(message = "El nombre del remitente es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        private String fullName;

        @NotBlank(message = "El lugar de trabajo es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        private String workplace;
    }

    @Getter @Setter
    public static class AddresseeData {
        @NotBlank(message = "El nombre del destinatario es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        private String fullName;

        @NotBlank(message = "El tipo de documento es obligatorio")
        @Size(max = 50, message = "Máximo 50 caracteres")
        private String documentType;

        @NotBlank(message = "El número de documento es obligatorio")
        @Pattern(regexp = "\\d{8}", message = "Debe tener exactamente 8 dígitos numéricos")
        private String documentNumber;

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "\\d{9}", message = "Debe tener exactamente 9 dígitos numéricos")
        private String phone;

        @NotBlank(message = "El gmail es obligatorio")
        @Email(message = "Correo inválido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        private String gmail;
    }

    @Getter @Setter
    public static class ShipmentData {
        private Integer codeId;

        @NotNull(message = "El peso es obligatorio")
        @DecimalMin(value = "0.01", message = "El peso debe ser mayor que 0")
        private BigDecimal packageWeight;

        @NotNull(message = "El tamaño es obligatorio")
        @DecimalMin(value = "0.01", message = "El tamaño debe ser mayor que 0")
        private BigDecimal packageSize;

        @NotBlank(message = "La dirección de entrega es obligatoria")
        @Size(max = 100, message = "Máximo 100 caracteres")
        private String deliveryLocation;

        @NotNull(message = "El ubigeo es obligatorio")
        private Integer ubigeoId;

        /** Solo de salida: departamento / provincia / distrito. */
        private Ubigeo ubigeo;
    }
}
