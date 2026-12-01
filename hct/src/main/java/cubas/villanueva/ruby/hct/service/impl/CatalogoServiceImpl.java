package cubas.villanueva.ruby.hct.service.impl;

import cubas.villanueva.ruby.hct.model.*;
import cubas.villanueva.ruby.hct.repository.*;
import cubas.villanueva.ruby.hct.service.CatalogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Devuelve las listas de sedes, remitente, profesores, carreras y cursos. */
@Service
@RequiredArgsConstructor
public class CatalogoServiceImpl implements CatalogoService {

   
    private final RemitenteRepository remitente;
    private final ubigeoRepository ubigeo;
   


   
   
    /** Lista todos los registros de promotores. */
    @Override
    public List<Remitente> remitente() { return remitente.findAll(); }

    /** Lista todos los registros de profesores. */
    @Override
    public List<ubigeo> ubigeo() { return ubigeo.findAll(); }

    /** Lista todos los registros de carreras. */
   
}
