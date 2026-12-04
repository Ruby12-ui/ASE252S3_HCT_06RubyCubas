package hct.cubas.villanueva.ruby.rest;

import hct.cubas.villanueva.ruby.model.Ubigeo;
import hct.cubas.villanueva.ruby.service.UbigeoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ubigeo")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
@Tag(name = "Ubigeo")
public class UbigeoController {
    private final UbigeoService service;

    @Operation(summary = "Listar departamentos / provincias / distritos")
    @GetMapping
    public List<Ubigeo> listar() {
        return service.listar();
    }
}
