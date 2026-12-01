package hct.cubas.villanueva.ruby.repository;

import hct.cubas.villanueva.ruby.model.Addressee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AddresseeRepository extends JpaRepository<Addressee, Integer> {
    Optional<Addressee> findFirstByDocumentTypeAndDocumentNumber(String documentType, String documentNumber);
}
