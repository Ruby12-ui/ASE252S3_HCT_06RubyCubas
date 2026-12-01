package cubas.villanueva.ruby.hct.rest;

import cubas.villanueva.ruby.hct.model.*;
import cubas.villanueva.ruby.hct.service.CatalogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Rutas de solo consulta (/api/catalogos): sirven para saber qué ids y códigos usar. */
@RestController
@RequestMapping("/api/catalogos")
@RequiredArgsConstructor
public class CatalogoRest {

    private final CatalogoService service;


    /** GET /promotores */
    @GetMapping("/remitente")
    public List<Remitente> promotores() { return service.remitente(); }

    /** GET /profesores */
    @GetMapping("/ubigeo")
    public List<ubigeo> profesores() { return service.ubigeo(); }

}
