package cubas.villanueva.ruby.hct.repository;

import cubas.villanueva.ruby.hct.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.*;

/** Acceso a la tabla promotor. */
public interface RemitenteRepository extends JpaRepository<Remitente, Long> {
    /** Busca un promotor por su código, por ejemplo PR001. */
    Optional<Remitente> findByCodigo(String codigo);
}
