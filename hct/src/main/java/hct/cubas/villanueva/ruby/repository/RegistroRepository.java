package hct.cubas.villanueva.ruby.repository;

import hct.cubas.villanueva.ruby.model.Registro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistroRepository extends JpaRepository<Registro, Integer> {
    List<Registro> findByDeletedAtIsNullOrderByRecordIdDesc();
    List<Registro> findByDeletedAtIsNotNullOrderByDeletedAtDesc();
}
