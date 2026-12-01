package cubas.villanueva.ruby.hct.service;

import cubas.villanueva.ruby.hct.model.Destinatario;
import java.util.List;

/** Contrato: qué se puede hacer con estudiantes. El código está en impl/EstudianteServiceImpl. */
public interface DestinatarioService {
    List<Destinatario> listar(boolean eliminados);
    Destinatario buscar(Long id);
    Destinatario registrar(Destinatario nuevo);
    Destinatario editar(Long id, Destinatario datos);
    Destinatario eliminar(Long id);
    Destinatario restaurar(Long id);
}
