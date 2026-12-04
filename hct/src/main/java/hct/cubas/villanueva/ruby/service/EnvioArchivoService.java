package hct.cubas.villanueva.ruby.service;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import hct.cubas.villanueva.ruby.model.EnvioDto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Importación (CSV / Excel) y exportación (Excel / PDF-HTML) de envíos. */
@Service
@RequiredArgsConstructor
public class EnvioArchivoService {
    private final EnvioService envios;
    private final Validator validator;

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ======================= IMPORTAR =======================
    public Map<String, Object> importar(MultipartFile file) throws IOException {
        String nombre = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        List<Map<String, String>> filas;
        if (nombre.endsWith(".csv")) filas = leerCsv(file.getBytes());
        else if (nombre.endsWith(".xlsx") || nombre.endsWith(".xls")) filas = leerExcel(file.getInputStream());
        else throw new IllegalArgumentException("Formato no soportado. Usa un archivo .csv, .xlsx o .xls");

        int importados = 0;
        List<String> errores = new ArrayList<>();
        for (int i = 0; i < filas.size(); i++) {
            int numFila = i + 2;
            try {
                EnvioDto dto = aDto(filas.get(i));
                Set<ConstraintViolation<EnvioDto>> fallos = validator.validate(dto);
                if (!fallos.isEmpty()) {
                    errores.add("Fila " + numFila + ": " + fallos.stream()
                            .map(c -> c.getPropertyPath() + " " + c.getMessage()).sorted().collect(Collectors.joining("; ")));
                    continue;
                }
                envios.crear(dto);
                importados++;
            } catch (Exception e) {
                errores.add("Fila " + numFila + ": " + e.getMessage());
            }
        }
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("totalFilas", filas.size());
        resultado.put("importados", importados);
        resultado.put("conErrores", errores.size());
        resultado.put("errores", errores);
        return resultado;
    }

    private List<Map<String, String>> leerCsv(byte[] bytes) throws IOException {
        String texto = new String(bytes, StandardCharsets.UTF_8);
        if (texto.startsWith("\uFEFF")) texto = texto.substring(1);
        String primera = texto.lines().findFirst().orElse("");
        char sep = primera.contains(";") && !primera.contains(",") ? ';' : ',';

        List<Map<String, String>> filas = new ArrayList<>();
        try (CSVReader reader = new CSVReaderBuilder(new StringReader(texto))
                .withCSVParser(new CSVParserBuilder().withSeparator(sep).build())
                .build()) {
            String[] cabecera = reader.readNext();
            if (cabecera == null) return filas;
            String[] cols = new String[cabecera.length];
            for (int i = 0; i < cabecera.length; i++) cols[i] = cabecera[i].trim().toLowerCase();
            String[] row;
            while ((row = reader.readNext()) != null) {
                Map<String, String> fila = new HashMap<>();
                for (int i = 0; i < cols.length && i < row.length; i++) {
                    fila.put(cols[i], row[i] == null ? "" : row[i].trim());
                }
                if (fila.values().stream().anyMatch(v -> !v.isBlank())) filas.add(fila);
            }
        } catch (com.opencsv.exceptions.CsvValidationException e) {
            throw new IOException("Error al leer CSV: " + e.getMessage(), e);
        }
        return filas;
    }

    private List<Map<String, String>> leerExcel(InputStream in) throws IOException {
        List<Map<String, String>> filas = new ArrayList<>();
        DataFormatter fmt = new DataFormatter();
        try (Workbook wb = WorkbookFactory.create(in)) {
            Sheet hoja = wb.getSheetAt(0);
            Row cabecera = hoja.getRow(hoja.getFirstRowNum());
            if (cabecera == null) return filas;
            List<String> cols = new ArrayList<>();
            for (int c = 0; c < cabecera.getLastCellNum(); c++) {
                Cell celda = cabecera.getCell(c);
                cols.add(celda == null ? "" : fmt.formatCellValue(celda).trim().toLowerCase());
            }
            for (int i = hoja.getFirstRowNum() + 1; i <= hoja.getLastRowNum(); i++) {
                Row row = hoja.getRow(i);
                if (row == null) continue;
                Map<String, String> fila = new HashMap<>();
                boolean vacia = true;
                for (int c = 0; c < cols.size(); c++) {
                    Cell celda = row.getCell(c);
                    String v = celda == null ? "" : fmt.formatCellValue(celda).trim();
                    if (!v.isEmpty()) vacia = false;
                    fila.put(cols.get(c), v);
                }
                if (!vacia) filas.add(fila);
            }
        }
        return filas;
    }

    private EnvioDto aDto(Map<String, String> f) {
        EnvioDto d = new EnvioDto();
        EnvioDto.SenderData s = new EnvioDto.SenderData();
        s.setFullName(f.get("remitente"));
        s.setWorkplace(f.get("lugar_trabajo"));
        d.setSender(s);

        EnvioDto.AddresseeData a = new EnvioDto.AddresseeData();
        a.setFullName(f.get("destinatario"));
        String tipo = f.get("tipo_doc");
        a.setDocumentType(tipo == null || tipo.isBlank() ? "DNI" : tipo);
        a.setDocumentNumber(f.get("n_doc"));
        a.setPhone(f.get("telefono"));
        a.setGmail(f.get("gmail"));
        d.setAddressee(a);

        EnvioDto.ShipmentData p = new EnvioDto.ShipmentData();
        p.setPackageWeight(decimal(f.get("peso"), "peso"));
        p.setPackageSize(decimal(f.get("tamano"), "tamano"));
        String ub = f.get("ubigeo_id");
        try {
            p.setUbigeoId(ub == null || ub.isBlank() ? null : Integer.valueOf(ub.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ubigeo_id inválido: " + ub);
        }
        p.setDeliveryLocation(f.get("direccion"));
        d.setShipment(p);
        return d;
    }

    private BigDecimal decimal(String v, String campo) {
        if (v == null || v.isBlank()) return null;
        try {
            return new BigDecimal(v.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " inválido: " + v);
        }
    }

    // ======================= EXPORTAR =======================
    private static String codigo(EnvioDto e) {
        Integer id = e.getShipment() != null && e.getShipment().getCodeId() != null
                ? e.getShipment().getCodeId() : e.getRecordId();
        return String.format("ENV-%04d", id == null ? 0 : id);
    }

    private static String destino(EnvioDto e) {
        if (e.getShipment() == null) return "";
        var u = e.getShipment().getUbigeo();
        String loc = e.getShipment().getDeliveryLocation() != null ? e.getShipment().getDeliveryLocation() : "";
        return loc + (u == null ? "" : " - " + u.getDistrict() + ", " + u.getProvince() + ", " + u.getDepartment());
    }

    public byte[] exportarExcel(boolean eliminados) throws IOException {
        List<EnvioDto> lista = envios.listar(eliminados);
        String[] cab = {"Código", "Remitente", "Lugar de trabajo", "Destinatario", "Documento",
                "Teléfono", "Gmail", "Peso (kg)", "Tamaño", "Departamento", "Provincia",
                "Distrito", "Dirección", "Creado"};
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet hoja = wb.createSheet("Envíos");
            org.apache.poi.ss.usermodel.Font negrita = wb.createFont();
            negrita.setBold(true);
            CellStyle estilo = wb.createCellStyle();
            estilo.setFont(negrita);
            Row h = hoja.createRow(0);
            for (int i = 0; i < cab.length; i++) {
                Cell c = h.createCell(i);
                c.setCellValue(cab[i]);
                c.setCellStyle(estilo);
            }
            int fila = 1;
            for (EnvioDto e : lista) {
                Row r = hoja.createRow(fila++);
                var ship = e.getShipment();
                var u = ship != null ? ship.getUbigeo() : null;
                Object[] vals = {
                        codigo(e),
                        e.getSender() != null ? e.getSender().getFullName() : "",
                        e.getSender() != null ? e.getSender().getWorkplace() : "",
                        e.getAddressee() != null ? e.getAddressee().getFullName() : "",
                        e.getAddressee() != null ? e.getAddressee().getDocumentType() + " " + e.getAddressee().getDocumentNumber() : "",
                        e.getAddressee() != null ? e.getAddressee().getPhone() : "",
                        e.getAddressee() != null ? e.getAddressee().getGmail() : "",
                        ship != null ? ship.getPackageWeight() : "",
                        ship != null ? ship.getPackageSize() : "",
                        u != null ? u.getDepartment() : "",
                        u != null ? u.getProvince() : "",
                        u != null ? u.getDistrict() : "",
                        ship != null ? ship.getDeliveryLocation() : "",
                        e.getCreatedAt() != null ? e.getCreatedAt().format(FECHA) : ""
                };
                for (int i = 0; i < vals.length; i++) {
                    Cell c = r.createCell(i);
                    if (vals[i] instanceof BigDecimal bd) c.setCellValue(bd.doubleValue());
                    else c.setCellValue(String.valueOf(vals[i]));
                }
            }
            for (int i = 0; i < cab.length; i++) hoja.autoSizeColumn(i);
            wb.write(out);
            return out.toByteArray();
        }
    }

    /** Genera un PDF sencillo usando HTML con openhtmltopdf. */
    public byte[] exportarPdf(boolean eliminados) {
        List<EnvioDto> lista = envios.listar(eliminados);
        String titulo = eliminados ? "Reporte de envíos eliminados" : "Reporte de envíos";

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><style>")
          .append("body{font-family:Arial,sans-serif;font-size:9px;margin:20px}")
          .append("h1{font-size:14px}p{font-size:9px}")
          .append("table{width:100%;border-collapse:collapse}")
          .append("th{background:#7083e6;color:#fff;padding:4px;text-align:left}")
          .append("td{padding:3px;border-bottom:1px solid #ddd}")
          .append("</style></head><body>")
          .append("<h1>").append(titulo).append("</h1>")
          .append("<p>Generado: ").append(LocalDateTime.now().format(FECHA))
          .append(" | Total: ").append(lista.size()).append("</p>")
          .append("<table><tr>")
          .append("<th>Código</th><th>Remitente</th><th>Destinatario</th>")
          .append("<th>Documento</th><th>Teléfono</th><th>Peso (kg)</th>")
          .append("<th>Tamaño</th><th>Destino</th></tr>");

        for (EnvioDto e : lista) {
            var ship = e.getShipment();
            sb.append("<tr>")
              .append("<td>").append(codigo(e)).append("</td>")
              .append("<td>").append(e.getSender() != null ? e.getSender().getFullName() : "").append("</td>")
              .append("<td>").append(e.getAddressee() != null ? e.getAddressee().getFullName() : "").append("</td>")
              .append("<td>").append(e.getAddressee() != null ? e.getAddressee().getDocumentType() + " " + e.getAddressee().getDocumentNumber() : "").append("</td>")
              .append("<td>").append(e.getAddressee() != null ? e.getAddressee().getPhone() : "").append("</td>")
              .append("<td>").append(ship != null ? ship.getPackageWeight() : "").append("</td>")
              .append("<td>").append(ship != null ? ship.getPackageSize() : "").append("</td>")
              .append("<td>").append(ship != null ? destino(e) : "").append("</td>")
              .append("</tr>");
        }
        sb.append("</table></body></html>");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        com.openhtmltopdf.pdfboxout.PdfRendererBuilder builder =
                new com.openhtmltopdf.pdfboxout.PdfRendererBuilder();
        builder.withHtmlContent(sb.toString(), null);
        builder.toStream(out);
        try {
            builder.run();
        } catch (Exception ex) {
            throw new RuntimeException("Error al generar PDF: " + ex.getMessage(), ex);
        }
        return out.toByteArray();
    }
}
