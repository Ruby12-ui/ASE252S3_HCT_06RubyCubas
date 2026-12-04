package hct.cubas.villanueva.ruby.repository;

import hct.cubas.villanueva.ruby.model.Registro;
import hct.cubas.villanueva.ruby.model.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Integer> {
    List<Shipment> findByRecordIn(Collection<Registro> records);
    Optional<Shipment> findFirstByRecord(Registro record);
}
