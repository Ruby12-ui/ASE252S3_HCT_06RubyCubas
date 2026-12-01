package cubas.villanueva.ruby.hct.service.impl;

import cubas.villanueva.ruby.hct.service.ArchivoService;
import cubas.villanueva.ruby.hct.service.DestinatarioService;
import cubas.villanueva.ruby.hct.model.Destinatario;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Importa estudiantes desde CSV o Excel y los exporta a Excel o PDF.
 * Orden de columnas: dni, nombres, apellidos, email, telefono.
 */
@Service
@RequiredArgsConstructor
public class ArchivoServiceImpl implements ArchivoService {

    private static final String[] COLUMNAS = {"DNI", "Nombres", "Apellidos", "Email", "Teléfono"};

    private final DestinatarioService estudianteService;
    private final Validator validator;
    private final TemplateEngine templateEngine;

    // ---------- IMPORTAR ----------
    /** Lee el archivo, valida fila por fila, guarda las correctas y reporta las erróneas. */
    @Override
    public Map<String, Object> importar(MultipartFile archivo) {
        String nombre = String.valueOf(archivo.getOriginalFilename()).toLowerCase();
        List<String[]> filas;
        try {
            /** Convierte el CSV en filas de texto (acepta coma o punto y coma). */
            if (nombre.endsWith(".csv")) filas = leerCsv(archivo);
            /** Convierte la primera hoja del Excel en filas de texto. */
            else if (nombre.endsWith(".xlsx")) filas = leerExcel(archivo);
            else throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo .csv o .xlsx");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer el archivo");
        }

        int importados = 0;
        List<String> errores = new ArrayList<>();
        for (int i = 0; i < filas.size(); i++) {
            String[] v = filas.get(i);
            Destinatario e = new Destinatario();
            e.setDni(v[0]);
            e.setNombres(v[1]);
            e.setApellidos(v[2]);
            e.setTelefono(v[4]);

            var fallos = validator.validate(e);
            if (!fallos.isEmpty()) {
                errores.add("Registro " + (i + 1) + ": " + fallos.iterator().next().getMessage());
                continue;
            }
            try {
                estudianteService.registrar(e);
                importados++;
            } catch (ResponseStatusException ex) {
                errores.add("Registro " + (i + 1) + ": " + ex.getReason());
            }
        }
        return Map.of("importados", importados, "rechazados", errores.size(), "errores", errores);
    }

    private List<String[]> leerCsv(MultipartFile archivo) throws IOException {
        String texto = new String(archivo.getBytes(), StandardCharsets.UTF_8).replace("\uFEFF", "");
        char separador = texto.lines().findFirst().orElse("").contains(";") ? ';' : ',';

        try (var lector = new CSVReaderBuilder(new StringReader(texto))
                .withCSVParser(new CSVParserBuilder().withSeparator(separador).build())
                .withSkipLines(1) // encabezado
                .build()) {
            List<String[]> filas = new ArrayList<>();
            for (String[] columnas : lector.readAll()) {
                if (String.join("", columnas).isBlank()) continue;
                String[] v = new String[COLUMNAS.length];
                for (int i = 0; i < v.length; i++) v[i] = i < columnas.length ? columnas[i].trim() : "";
                filas.add(v);
            }
            return filas;
        } catch (CsvException e) {
            throw new IOException(e);
        }
    }

    private List<String[]> leerExcel(MultipartFile archivo) throws IOException {
        List<String[]> filas = new ArrayList<>();
        DataFormatter formato = new DataFormatter();
        try (InputStream in = archivo.getInputStream(); Workbook libro = WorkbookFactory.create(in)) {
            for (Row row : libro.getSheetAt(0)) {
                if (row.getRowNum() == 0) continue; // encabezado
                String[] v = new String[COLUMNAS.length];
                for (int i = 0; i < v.length; i++) v[i] = formato.formatCellValue(row.getCell(i)).trim();
                if (String.join("", v).isEmpty()) continue;
                // Excel borra los ceros iniciales del DNI
                if (v[0].matches("\\d{1,7}")) v[0] = "0".repeat(8 - v[0].length()) + v[0];
                filas.add(v);
            }
        }
        return filas;
    }

    // ---------- EXPORTAR ----------
    /** Prepara los estudiantes activos para exportarlos. */
    private List<String[]> datos() {
        return estudianteService.listar(false).stream()
                .map(e -> new String[]{e.getDni(), e.getNombres(), e.getApellidos(),
                        e.getTelefono() == null ? "" : e.getTelefono()})
                .toList();
    }

    /** Genera el archivo Excel con Apache POI. */
    @Override
    public byte[] excel() throws IOException {
        try (Workbook libro = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet("Estudiantes");
            List<String[]> filas = new ArrayList<>();
            filas.add(COLUMNAS);
            filas.addAll(datos());
            for (int f = 0; f < filas.size(); f++) {
                Row row = hoja.createRow(f);
                for (int c = 0; c < COLUMNAS.length; c++) row.createCell(c).setCellValue(filas.get(f)[c]);
            }
            for (int c = 0; c < COLUMNAS.length; c++) hoja.setColumnWidth(c, 28 * 256);
            libro.write(out);
            return out.toByteArray();
        }
    }

    /** Genera el PDF a partir de la plantilla HTML. */
    @Override
    public byte[] pdf() throws IOException {
        // 1. Thymeleaf llena la plantilla  2. OpenHTML la convierte a PDF
        Context contexto = new Context();
        contexto.setVariable("columnas", COLUMNAS);
        contexto.setVariable("filas", datos());
        String html = templateEngine.process("reporte-estudiantes", contexto);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder pdf = new PdfRendererBuilder();
            pdf.withHtmlContent(html, null);
            pdf.toStream(out);
            pdf.run();
            return out.toByteArray();
        }
    }
}
