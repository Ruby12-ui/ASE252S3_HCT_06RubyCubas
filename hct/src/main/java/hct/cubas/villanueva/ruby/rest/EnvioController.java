package hct.cubas.villanueva.ruby.rest;

import hct.cubas.villanueva.ruby.model.EnvioDto;
import hct.cubas.villanueva.ruby.service.EnvioArchivoService;
import hct.cubas.villanueva.ruby.service.EnvioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/envios")
@CrossOrigin(origins = "http://localhost:4200", exposedHeaders = HttpHeaders.CONTENT_DISPOSITION)
@RequiredArgsConstructor
@Tag(name = "Envíos", description = "CRUD, eliminación/restauración lógica, importación y exportación")
public class EnvioController {
    private final EnvioService service;
    private final EnvioArchivoService archivos;

    @Operation(summary = "Listar envíos (eliminados=false activos, eliminados=true solo eliminados lógicamente)")
    @GetMapping
    public List<EnvioDto> listar(@RequestParam(defaultValue = "false") boolean eliminados) {
        return service.listar(eliminados);
    }

    @Operation(summary = "Obtener un envío por id de registro")
    @GetMapping("/{id}")
    public EnvioDto obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @Operation(summary = "Registrar un envío")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnvioDto crear(@Valid @RequestBody EnvioDto dto) {
        return service.crear(dto);
    }

    @Operation(summary = "Editar un envío")
    @PutMapping("/{id}")
    public EnvioDto actualizar(@PathVariable Integer id, @Valid @RequestBody EnvioDto dto) {
        return service.actualizar(id, dto);
    }

    @Operation(summary = "Eliminación lógica (marca deleted_at)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }

    @Operation(summary = "Restauración lógica (limpia deleted_at y marca restored_at)")
    @PatchMapping("/{id}/restaurar")
    public EnvioDto restaurar(@PathVariable Integer id) {
        return service.restaurar(id);
    }

    @Operation(summary = "Importar envíos desde un archivo CSV o Excel (.xlsx)")
    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> importar(@RequestPart("file") MultipartFile file) throws IOException {
        return archivos.importar(file);
    }

    @Operation(summary = "Exportar envíos en PDF")
    @GetMapping("/exportar/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(defaultValue = "false") boolean eliminados) {
        return descarga(archivos.exportarPdf(eliminados), "reporte-envios.pdf", MediaType.APPLICATION_PDF);
    }

    @Operation(summary = "Exportar envíos en Excel (.xlsx)")
    @GetMapping("/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel(@RequestParam(defaultValue = "false") boolean eliminados) throws IOException {
        return descarga(archivos.exportarExcel(eliminados), "reporte-envios.xlsx",
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    private ResponseEntity<byte[]> descarga(byte[] datos, String nombre, MediaType tipo) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nombre).build().toString())
                .contentType(tipo)
                .body(datos);
    }
}
