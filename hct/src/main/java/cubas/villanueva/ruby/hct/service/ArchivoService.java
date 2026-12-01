package cubas.villanueva.ruby.hct.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Map;

/** Contrato: importar y exportar archivos. El código está en impl/ArchivoServiceImpl. */
public interface ArchivoService {
    Map<String, Object> importar(MultipartFile archivo);
    byte[] excel() throws IOException;
    byte[] pdf() throws IOException;
}
