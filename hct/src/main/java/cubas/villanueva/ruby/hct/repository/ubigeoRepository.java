package cubas.villanueva.ruby.hct.repository;

import cubas.villanueva.ruby.hct.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.*;

/** Acceso a la tabla de profesores. JpaRepository ya trae guardar, buscar y listar. */
public interface ubigeoRepository extends JpaRepository<ubigeo, Long> {

}
