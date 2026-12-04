package hct.cubas.villanueva.ruby.service;

import hct.cubas.villanueva.ruby.model.Ubigeo;
import hct.cubas.villanueva.ruby.repository.UbigeoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UbigeoService {
    private final UbigeoRepository ubigeos;

    public List<Ubigeo> listar() {
        return ubigeos.findAll();
    }
}
