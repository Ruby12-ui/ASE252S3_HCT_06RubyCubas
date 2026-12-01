package hct.cubas.villanueva.ruby.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sender")
@Getter @Setter @NoArgsConstructor
public class Sender {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sender_id")
    private Integer senderId;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(length = 100)
    private String workplace;
}
