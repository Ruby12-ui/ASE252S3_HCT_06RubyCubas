package cubas.villanueva.ruby.hct.repository;

import cubas.villanueva.ruby.hct.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.*;

/** Consultas de matrículas. */
public interface RegistroRepository extends JpaRepository<Registro, Long> {
    /** Lista las activas. */
    List<Registro> findByDeletedAtIsNullOrderById();
    /** Lista las eliminadas. */
    List<Registro> findByDeletedAtIsNotNullOrderById();
    /** Matrículas activas de un estudiante. */
    List<Registro> findByEstudianteAndDeletedAtIsNull(Destinatario destinatario);
    /** Matrículas que se eliminaron en el mismo instante que el estudiante. */
    List<Registro> findByEstudianteAndDeletedAt(Destinatario destinatario, LocalDateTime deletedAt);
    /** Sirve para detectar una matrícula duplicada. */
    Optional<Registro> findByEstudianteAndCarreraAndPeriodoAndDeletedAtIsNull(
            Destinatario destinatario);

    /** Cuenta las matrículas activas de cada promotor (para comisiones). */
    @Query("select m.promotor.codigo as codigo, m.promotor.nombre as promotor, count(m) as matriculas "
            + "from Matricula m where m.deletedAt is null "
            + "group by m.promotor.codigo, m.promotor.nombre order by count(m) desc")
    List<Map<String, Object>> contarPorPromotor();
}
