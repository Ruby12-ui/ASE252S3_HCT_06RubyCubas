package cubas.villanueva.ruby.hct.service;

import cubas.villanueva.ruby.hct.model.ubigeo;
import cubas.villanueva.ruby.hct.model.Remitente;
import java.util.List;

/** Contrato: consultar los catálogos. El código está en impl/CatalogoServiceImpl. */
public interface CatalogoService {
    List<Remitente> remitente();
    List<ubigeo> ubigeo();
}
