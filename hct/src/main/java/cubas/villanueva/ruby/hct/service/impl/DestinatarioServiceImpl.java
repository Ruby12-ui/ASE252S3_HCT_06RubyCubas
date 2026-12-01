package cubas.villanueva.ruby.hct.service.impl;

import cubas.villanueva.ruby.hct.service.DestinatarioService;
import cubas.villanueva.ruby.hct.model.Destinatario;
import cubas.villanueva.ruby.hct.model.Registro;
import cubas.villanueva.ruby.hct.repository.DestinatarioRepository;
import cubas.villanueva.ruby.hct.repository.RegistroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Reglas de negocio de los estudiantes.
 * @Transactional: si algo falla, no se guarda nada a medias.
 */
@Service
@RequiredArgsConstructor
public class DestinatarioServiceImpl implements DestinatarioService {

    private final DestinatarioRepository estudiantes;
    private final RegistroRepository matriculas;

    /** Devuelve los estudiantes activos o los eliminados. */
    @Override
    public List<Destinatario> listar(boolean eliminados) {
        return eliminados ? estudiantes.findByDeletedAtIsNotNullOrderById()
                          : estudiantes.findByDeletedAtIsNullOrderById();
    }

    /** Busca por id; si no existe responde error 404. */
    @Override
    public Destinatario buscar(Long id) {
        return estudiantes.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el estudiante " + id));
    }

    /** Registra un estudiante nuevo si su DNI y correo no están repetidos. */
    @Override
    @Transactional
    public Destinatario registrar(Destinatario nuevo) {
        validarUnico(nuevo, null);
        nuevo.setId(null);
        nuevo.setDeletedAt(null);
        return estudiantes.save(nuevo);
    }

    /** Modifica los datos de un estudiante activo. */
    @Override
    @Transactional
    public Destinatario editar(Long id, Destinatario datos) {
        Destinatario actual = buscar(id);
        if (actual.getDeletedAt() != null) {
            throw conflicto("El estudiante está eliminado, primero restáurelo");
        }
        validarUnico(datos, id);
        actual.setDni(datos.getDni());
        actual.setNombres(datos.getNombres());
        actual.setApellidos(datos.getApellidos());
        actual.setTelefono(datos.getTelefono());
        return estudiantes.save(actual);
    }

    /** Borrado lógico: guarda la fecha en deleted_at. También anula sus matrículas. */
    @Override
    @Transactional
    public Destinatario eliminar(Long id) {
        Destinatario e = buscar(id);
        if (e.getDeletedAt() != null) throw conflicto("El estudiante ya está eliminado");

        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        for (Registro m : matriculas.findByEstudianteAndDeletedAtIsNull(e)) {
            m.setDeletedAt(ahora);
        }
        e.setDeletedAt(ahora);
        return estudiantes.save(e);
    }

    /** Reactiva al estudiante y las matrículas que se anularon junto con él. */
    @Override
    @Transactional
    public Destinatario restaurar(Long id) {
        Destinatario e = buscar(id);
        if (e.getDeletedAt() == null) throw conflicto("El estudiante ya está activo");
        validarUnico(e, id);

        LocalDateTime ahora = LocalDateTime.now();
        // Restaura solo las matrículas que se anularon junto con el estudiante
        for (Registro m : matriculas.findByEstudianteAndDeletedAt(e, e.getDeletedAt())) {
            m.setDeletedAt(null);
            m.setRestoredAt(ahora);
        }
        e.setDeletedAt(null);
        e.setRestoredAt(ahora);
        return estudiantes.save(e);
    }

    /** No permite dos estudiantes activos con el mismo DNI o correo. */
    private void validarUnico(Destinatario datos, Long idActual) {
        estudiantes.findByDniAndDeletedAtIsNull(datos.getDni())
                .filter(o -> !o.getId().equals(idActual))
                .ifPresent(o -> { throw conflicto("Ya existe un estudiante con el DNI " + datos.getDni()); });
    }

    /** Crea el error 409 (conflicto) con un mensaje. */
    private ResponseStatusException conflicto(String mensaje) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensaje);
    }
}
