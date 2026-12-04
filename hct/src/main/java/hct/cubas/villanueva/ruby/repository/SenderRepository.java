package hct.cubas.villanueva.ruby.repository;

import hct.cubas.villanueva.ruby.model.Sender;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SenderRepository extends JpaRepository<Sender, Integer> {
    Optional<Sender> findFirstByFullNameIgnoreCase(String fullName);
}
