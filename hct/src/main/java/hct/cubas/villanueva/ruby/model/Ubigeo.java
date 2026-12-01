package hct.cubas.villanueva.ruby.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ubigeo")
@Getter @Setter @NoArgsConstructor
public class Ubigeo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 50)
    private String department;

    @Column(length = 50)
    private String province;

    @Column(length = 50)
    private String district;

    public Ubigeo(String department, String province, String district) {
        this.department = department;
        this.province = province;
        this.district = district;
    }
}
