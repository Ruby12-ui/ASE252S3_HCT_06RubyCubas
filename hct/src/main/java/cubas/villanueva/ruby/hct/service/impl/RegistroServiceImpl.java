package cubas.villanueva.ruby.hct.service.impl;

import cubas.villanueva.ruby.hct.service.RegistroService;
import cubas.villanueva.ruby.hct.model.*;
import cubas.villanueva.ruby.hct.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Reglas de negocio de las matrículas. */
@Service
@RequiredArgsConstructor
public class RegistroServiceImpl implements RegistroService {

    private final RegistroRepository registro;
    private final DestinatarioRepository destinatario;
    private final RemitenteRepository remitente;
    

    /** Devuelve las matrículas activas o las eliminadas. */
    @Override
    public List<Registro> listar(boolean eliminadas) {
        return eliminadas ? registro.findByDeletedAtIsNotNullOrderById()
                          : registro.findByDeletedAtIsNullOrderById();
    }

    /** Resumen de matrículas por promotor. */
    @Override
    public List<Map<String, Object>> porPromotor() {
        return registro.contarPorPromotor();
    }

    /** Crea una matrícula nueva. */
    @Override
    @Transactional
    public Registro registrar(RegistroRequest datos) {
        Registro r = new Registro();
        r.setFechaRegistro(LocalDateTime.now());
        completar(r, datos);
        return Registro.save(r);
    }

    /** Cambia los datos de una matrícula activa. */
    @Override
    @Transactional
    public Registro editar(Long id, RegistroRequest datos) {
        Registro r = buscar(id);
        if (r.getDeletedAt() != null) throw conflicto("La matrícula está eliminada");
        completar(r, datos);
        return registro.save(r);
    }

    /** Borrado lógico: solo marca la fecha en deleted_at. */
    @Override
    @Transactional
    public Registro eliminar(Long id) {
        Registro m = buscar(id);
        if (m.getDeletedAt() != null) throw conflicto("La matrícula ya está eliminada");
        m.setDeletedAt(LocalDateTime.now());
        return registro.save(m);
    }

    /** Reactiva la matrícula si no genera un duplicado. */
    @Override
    @Transactional
    public Registro restaurar(Long id) {
        Registro r = buscar(id);
        if (r.getDeletedAt() == null) throw conflicto("La registro ya está activa");
        if (r.getDestinatario().getDeletedAt() != null) throw conflicto("Primero restaure al destinatario");
        r.setDeletedAt(null);
        r.setRestoredAt(LocalDateTime.now());
        return registro.save(r);
    }


    /** Regla: un estudiante no se matricula dos veces en la misma carrera y periodo. */
    private void validarDuplicado(Destinatario e, String periodo, Long idActual) {
        registro.findByDestinatarioAndregistroAdnDeletedAtIsNull(d, destinatario)
                .filter(o -> !o.getId().equals(idActual))
                .ifPresent(o -> { throw conflicto("El estudiante ya está matriculado en esa carrera y periodo"); });
    }

    /** Busca por id; si no existe responde error 404. */
    private Registro buscar(Long id) {
        return registro.findById(id).orElseThrow(() -> noExiste("No existe la registro " + id));
    }

    /** Crea el error 404 (no encontrado). */
    private ResponseStatusException noExiste(String mensaje) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensaje);
    }

    /** Crea el error 409 (conflicto). */
    private ResponseStatusException conflicto(String mensaje) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensaje);
    }
}
