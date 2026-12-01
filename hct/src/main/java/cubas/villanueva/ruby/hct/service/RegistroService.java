package cubas.villanueva.ruby.hct.service;

import cubas.villanueva.ruby.hct.model.Registro;
import cubas.villanueva.ruby.hct.model.RegistroRequest;
import java.util.List;
import java.util.Map;

/** Contrato: qué se puede hacer con matrículas. El código está en impl/MatriculaServiceImpl. */
public interface RegistroService {
    List<Registro> listar(boolean eliminadas);
    List<Map<String, Object>> porPromotor();
    Registro registrar(RegistroRequest datos);
    Registro editar(Long id, RegistroRequest datos);
    Registro eliminar(Long id);
    Registro restaurar(Long id);
}
