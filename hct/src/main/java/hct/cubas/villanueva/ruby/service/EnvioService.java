package hct.cubas.villanueva.ruby.service;

import hct.cubas.villanueva.ruby.model.*;
import hct.cubas.villanueva.ruby.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Lógica de negocio de los envíos: CRUD + eliminación/restauración lógica. */
@Service
@RequiredArgsConstructor
public class EnvioService {
    private final RegistroRepository registros;
    private final SenderRepository senders;
    private final AddresseeRepository addressees;
    private final ShipmentRepository shipments;
    private final UbigeoRepository ubigeos;

    @Transactional(readOnly = true)
    public List<EnvioDto> listar(boolean eliminados) {
        List<Registro> lista = eliminados
                ? registros.findByDeletedAtIsNotNullOrderByDeletedAtDesc()
                : registros.findByDeletedAtIsNullOrderByRecordIdDesc();
        if (lista.isEmpty()) return List.of();
        Map<Integer, Shipment> porRegistro = shipments.findByRecordIn(lista).stream()
                .collect(Collectors.toMap(s -> s.getRecord().getRecordId(), Function.identity(), (a, b) -> a));
        return lista.stream().map(r -> toDto(r, porRegistro.get(r.getRecordId()))).toList();
    }

    @Transactional(readOnly = true)
    public EnvioDto obtener(Integer id) {
        Registro r = buscar(id);
        return toDto(r, shipments.findFirstByRecord(r).orElse(null));
    }

    /** REGISTRAR */
    @Transactional
    public EnvioDto crear(EnvioDto dto) {
        LocalDateTime ahora = LocalDateTime.now();
        Registro r = new Registro();
        r.setSender(resolverSender(dto.getSender()));
        r.setAddressee(resolverAddressee(dto.getAddressee()));
        r.setCreatedAt(ahora);
        r.setUpdatedAt(ahora);
        registros.save(r);

        Shipment s = new Shipment();
        s.setRecord(r);
        aplicarShipment(s, dto.getShipment());
        shipments.save(s);
        return toDto(r, s);
    }

    /** EDITAR */
    @Transactional
    public EnvioDto actualizar(Integer id, EnvioDto dto) {
        Registro r = buscar(id);
        if (r.getDeletedAt() != null) throw new IllegalArgumentException("No se puede editar un envío eliminado. Restáuralo primero.");
        r.setSender(resolverSender(dto.getSender()));
        r.setAddressee(resolverAddressee(dto.getAddressee()));
        r.setUpdatedAt(LocalDateTime.now());
        registros.save(r);

        Shipment s = shipments.findFirstByRecord(r).orElseGet(() -> {
            Shipment n = new Shipment();
            n.setRecord(r);
            return n;
        });
        aplicarShipment(s, dto.getShipment());
        shipments.save(s);
        return toDto(r, s);
    }

    /** ELIMINACIÓN LÓGICA: solo marca deleted_at. */
    @Transactional
    public void eliminar(Integer id) {
        Registro r = buscar(id);
        if (r.getDeletedAt() == null) {
            r.setDeletedAt(LocalDateTime.now());
            r.setUpdatedAt(LocalDateTime.now());
            registros.save(r);
        }
    }

    /** RESTAURACIÓN LÓGICA: limpia deleted_at y marca restored_at. */
    @Transactional
    public EnvioDto restaurar(Integer id) {
        Registro r = buscar(id);
        if (r.getDeletedAt() == null) throw new IllegalArgumentException("El envío no está eliminado.");
        r.setDeletedAt(null);
        r.setRestoredAt(LocalDateTime.now());
        r.setUpdatedAt(LocalDateTime.now());
        registros.save(r);
        return toDto(r, shipments.findFirstByRecord(r).orElse(null));
    }

    // ---------- auxiliares ----------
    private Registro buscar(Integer id) {
        return registros.findById(id).orElseThrow(() -> new NoSuchElementException("Envío no encontrado: " + id));
    }

    private Sender resolverSender(EnvioDto.SenderData d) {
        Sender s = senders.findFirstByFullNameIgnoreCase(d.getFullName().trim()).orElseGet(Sender::new);
        s.setFullName(d.getFullName().trim());
        s.setWorkplace(d.getWorkplace().trim());
        return senders.save(s);
    }

    private Addressee resolverAddressee(EnvioDto.AddresseeData d) {
        LocalDateTime ahora = LocalDateTime.now();
        Addressee a = addressees.findFirstByDocumentTypeAndDocumentNumber(d.getDocumentType().trim(), d.getDocumentNumber())
                .orElseGet(() -> {
                    Addressee n = new Addressee();
                    n.setCreatedAt(ahora);
                    return n;
                });
        a.setFullName(d.getFullName().trim());
        a.setDocumentType(d.getDocumentType().trim());
        a.setDocumentNumber(d.getDocumentNumber());
        a.setPhone(d.getPhone());
        a.setGmail(d.getGmail().trim());
        a.setUpdatedAt(ahora);
        return addressees.save(a);
    }

    private void aplicarShipment(Shipment s, EnvioDto.ShipmentData d) {
        s.setPackageWeight(d.getPackageWeight());
        s.setPackageSize(d.getPackageSize());
        s.setDeliveryLocation(d.getDeliveryLocation().trim());
        s.setUbigeo(ubigeos.findById(d.getUbigeoId())
                .orElseThrow(() -> new IllegalArgumentException("Ubigeo no válido: " + d.getUbigeoId())));
    }

    private EnvioDto toDto(Registro r, Shipment s) {
        EnvioDto d = new EnvioDto();
        d.setRecordId(r.getRecordId());

        EnvioDto.SenderData sd = new EnvioDto.SenderData();
        sd.setFullName(r.getSender().getFullName());
        sd.setWorkplace(r.getSender().getWorkplace());
        d.setSender(sd);

        Addressee a = r.getAddressee();
        EnvioDto.AddresseeData ad = new EnvioDto.AddresseeData();
        ad.setFullName(a.getFullName());
        ad.setDocumentType(a.getDocumentType());
        ad.setDocumentNumber(a.getDocumentNumber());
        ad.setPhone(a.getPhone());
        ad.setGmail(a.getGmail());
        d.setAddressee(ad);

        if (s != null) {
            EnvioDto.ShipmentData p = new EnvioDto.ShipmentData();
            p.setCodeId(s.getCodeId());
            p.setPackageWeight(s.getPackageWeight());
            p.setPackageSize(s.getPackageSize());
            p.setDeliveryLocation(s.getDeliveryLocation());
            p.setUbigeoId(s.getUbigeo().getId());
            p.setUbigeo(s.getUbigeo());
            d.setShipment(p);
        }
        d.setCreatedAt(r.getCreatedAt());
        d.setUpdatedAt(r.getUpdatedAt());
        d.setDeletedAt(r.getDeletedAt());
        d.setRestoredAt(r.getRestoredAt());
        return d;
    }
}
