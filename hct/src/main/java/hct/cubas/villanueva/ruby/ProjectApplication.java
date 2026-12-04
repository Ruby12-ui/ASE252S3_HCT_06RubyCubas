package hct.cubas.villanueva.ruby;

import hct.cubas.villanueva.ruby.model.Ubigeo;
import hct.cubas.villanueva.ruby.repository.UbigeoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class ProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectApplication.class, args);
    }

    /** Carga la tabla ubigeo la primera vez (ids 1..15). */
    @Bean
    CommandLineRunner cargarUbigeo(UbigeoRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            Object[][] datos = {
                    {"Lima", "Lima", new String[]{"Miraflores", "San Isidro", "Surco", "Lince"}},
                    {"Lima", "Huaral", new String[]{"Huaral", "Chancay"}},
                    {"Callao", "Callao", new String[]{"Callao", "Bellavista", "La Punta"}},
                    {"Arequipa", "Arequipa", new String[]{"Cercado", "Cayma", "Yanahuara"}},
                    {"Cusco", "Cusco", new String[]{"Cusco", "San Blas", "Wanchaq"}}
            };
            List<Ubigeo> lista = new ArrayList<>();
            for (Object[] fila : datos)
                for (String distrito : (String[]) fila[2])
                    lista.add(new Ubigeo((String) fila[0], (String) fila[1], distrito));
            repo.saveAll(lista);
        };
    }
}
