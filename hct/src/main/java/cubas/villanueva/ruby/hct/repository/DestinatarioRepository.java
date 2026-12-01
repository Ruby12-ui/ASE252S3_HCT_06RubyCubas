package cubas.villanueva.ruby.hct.repository;

import cubas.villanueva.ruby.hct.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.*;

/** Consultas de estudiantes. Spring arma el SQL a partir del nombre del método. */
public interface DestinatarioRepository extends JpaRepository<Destinatario, Long> {
    /** Lista los activos. */
    List<Destinatario> findByDeletedAtIsNullOrderById();
    /** Lista los eliminados. */
    List<Destinatario> findByDeletedAtIsNotNullOrderById();
    /** Busca un estudiante activo por DNI. */
    Optional<Destinatario> findByDniAndDeletedAtIsNull(String dni);
    /** Busca un estudiante activo por correo. */
    Optional<Destinatario> findByEmailAndDeletedAtIsNull(String email);
}
