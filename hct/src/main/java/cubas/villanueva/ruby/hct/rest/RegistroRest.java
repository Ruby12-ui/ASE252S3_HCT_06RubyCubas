package cubas.villanueva.ruby.hct.rest;

import cubas.villanueva.ruby.hct.model.Registro;
import cubas.villanueva.ruby.hct.model.RegistroRequest;
import cubas.villanueva.ruby.hct.service.RegistroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Rutas de la API para matrículas (/api/matriculas). */
@RestController
@RequestMapping("/api/matriculas")
@RequiredArgsConstructor
public class RegistroRest {

    private final RegistroService service;

    /** GET: lista activas. Con ?eliminadas=true lista las eliminadas. */
    @GetMapping
    public List<Registro> listar(@RequestParam(name = "eliminadas", defaultValue = "false") boolean eliminadas) {
        return service.listar(eliminadas);
    }

    /** POST: matricula a un estudiante. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Registro registrar(@Valid @RequestBody RegistroRequest datos) {
        return service.registrar(datos);
    }

    /** PUT /{id}: edita. */
    @PutMapping("/{id}")
    public Registro editar(@PathVariable("id") Long id, @Valid @RequestBody RegistroRequest datos) {
        return service.editar(id, datos);
    }

    /** DELETE /{id}: eliminación lógica. */
    @DeleteMapping("/{id}")
    public Registro eliminar(@PathVariable("id") Long id) {
        return service.eliminar(id);
    }

    /** PATCH /{id}/restaurar: restaura. */
    @PatchMapping("/{id}/restaurar")
    public Registro restaurar(@PathVariable("id") Long id) {
        return service.restaurar(id);
    }

    /** GET /por-promotor: matrículas por vendedor. */
    @GetMapping("/por-promotor")
    public List<Map<String, Object>> porPromotor() {
        return service.porPromotor();
    }
}
