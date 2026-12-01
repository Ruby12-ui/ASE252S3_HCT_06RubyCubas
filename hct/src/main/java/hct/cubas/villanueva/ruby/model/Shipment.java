package hct.cubas.villanueva.ruby.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "shipment")
@Getter @Setter @NoArgsConstructor
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "code_id")
    private Integer codeId;

    @Column(name = "package_weight", precision = 12, scale = 2)
    private BigDecimal packageWeight;

    @Column(name = "package_size", precision = 12, scale = 2)
    private BigDecimal packageSize;

    @Column(name = "delivery_location", length = 100)
    private String deliveryLocation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "record_code_id")
    private Registro record;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ubigeo_id")
    private Ubigeo ubigeo;
}
