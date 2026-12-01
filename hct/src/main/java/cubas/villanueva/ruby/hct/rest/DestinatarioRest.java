package cubas.villanueva.ruby.hct.rest;

import cubas.villanueva.ruby.hct.model.Destinatario;
import cubas.villanueva.ruby.hct.service.ArchivoService;
import cubas.villanueva.ruby.hct.service.DestinatarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Rutas de la API para estudiantes (/api/estudiantes).
 * Recibe la petición y llama al servicio; las reglas no van aquí.
 */
@RestController
@RequestMapping("/api/destinatario")
@RequiredArgsConstructor
public class DestinatarioRest {

    private final DestinatarioService service;
    private final ArchivoService archivos;

    /** GET: lista activos. Con ?eliminados=true lista los eliminados. */
    @GetMapping
    public List<Destinatario> listar(@RequestParam(name = "eliminados", defaultValue = "false") boolean eliminados) {
        return service.listar(eliminados);
    }

    /** POST: registra un estudiante. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Destinatario registrar(@Valid @RequestBody Destinatario estudiante) {
        return service.registrar(estudiante);
    }

    /** PUT /{id}: edita. */
    @PutMapping("/{id}")
    public Destinatario editar(@PathVariable("id") Long id, @Valid @RequestBody Destinatario estudiante) {
        return service.editar(id, estudiante);
    }

    /** DELETE /{id}: eliminación lógica. */
    @DeleteMapping("/{id}")
    public Destinatario eliminar(@PathVariable("id") Long id) {
        return service.eliminar(id);
    }

    /** PATCH /{id}/restaurar: restaura. */
    @PatchMapping("/{id}/restaurar")
    public Destinatario restaurar(@PathVariable("id") Long id) {
        return service.restaurar(id);
    }

    /** POST /importar: recibe un CSV o Excel en el campo "archivo". */
    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> importar(@RequestPart("archivo") MultipartFile archivo) {
        return archivos.importar(archivo);
    }

    /** GET /exportar/pdf: descarga el PDF. */
    @GetMapping(value = "/exportar/pdf", produces = "application/pdf")
    public ResponseEntity<byte[]> pdf() throws IOException {
        return descargar(archivos.pdf(), "estudiantes.pdf", "application/pdf");
    }

    @GetMapping(value = "/exportar/excel",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    /** GET /exportar/excel: descarga el Excel. */
    public ResponseEntity<byte[]> excel() throws IOException {
        return descargar(archivos.excel(), "estudiantes.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    /** Arma la respuesta para que el navegador descargue el archivo. */
    private ResponseEntity<byte[]> descargar(byte[] datos, String nombre, String tipo) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(MediaType.parseMediaType(tipo))
                .body(datos);
    }
}
