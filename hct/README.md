# WebExpress – Backend (Spring Boot 3 + Java 17)

Paquete base: `hct.cubas.villanueva.ruby`  ·  Puerto: **8080**  ·  Swagger UI: **http://localhost:8080/swagger-ui.html**

## Ejecutar
**Opción A – sin instalar base de datos (H2 en memoria, ideal para probar):**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
**Opción B – SQL Server:** crea la base `webexpress`, ajusta usuario/clave en `src/main/resources/application.properties` y ejecuta:
```bash
mvn spring-boot:run
```
Las tablas (`sender`, `addressee`, `record`, `shipment`, `ubigeo`) se crean solas y `ubigeo` se llena con 15 distritos de ejemplo (ids 1–15).

## Requisitos de la guía → endpoints (Swagger / Postman)
| Requisito | Endpoint |
|---|---|
| Registrar | `POST /api/envios` |
| Editar | `PUT /api/envios/{id}` |
| Eliminar (lógico) | `DELETE /api/envios/{id}` |
| Restaurar (lógico) | `PATCH /api/envios/{id}/restaurar` |
| Listar | `GET /api/envios?eliminados=false\|true` · `GET /api/envios/{id}` |
| Importar CSV / Excel (≥ 10 registros) | `POST /api/envios/importar` (form-data, clave `file`) |
| Exportar PDF (≥ 10 registros) | `GET /api/envios/exportar/pdf` |
| Exportar Excel (≥ 10 registros) | `GET /api/envios/exportar/excel` |
| Ubigeo | `GET /api/ubigeo` |

### Cómo probar en Postman
1. **Importar:** `POST http://localhost:8080/api/envios/importar` → Body → *form-data* → clave `file` (tipo File) → elige `datos-ejemplo.csv` o `datos-ejemplo.xlsx` (12 registros). Responde `{ totalFilas, importados, conErrores, errores[] }`.
2. **Exportar:** `GET /api/envios/exportar/pdf` o `/excel` → botón **Send and Download**.
3. **Registrar** (`POST /api/envios`, JSON):
```json
{
  "sender": { "fullName": "Carlos Rojas", "workplace": "Almacén Central" },
  "addressee": { "fullName": "Ana Torres", "documentType": "DNI", "documentNumber": "45678912", "phone": "987654321", "gmail": "ana@gmail.com" },
  "shipment": { "packageWeight": 2.5, "packageSize": 1.2, "deliveryLocation": "Av. Larco 123", "ubigeoId": 1 }
}
```
4. **Editar:** el mismo JSON con `PUT /api/envios/1`. **Eliminar:** `DELETE /api/envios/1`. **Ver eliminados:** `GET /api/envios?eliminados=true`. **Restaurar:** `PATCH /api/envios/1/restaurar`.

### Formato del archivo a importar
Columnas (en cualquier orden, con cabecera): `remitente, lugar_trabajo, destinatario, tipo_doc, n_doc, telefono, gmail, peso, tamano, ubigeo_id, direccion`.
Acepta `.csv` (separador `,` o `;`), `.xlsx` y `.xls`. Cada fila se valida; las inválidas se reportan en `errores` y las demás se importan.

### Validaciones
DNI/n_doc: 8 dígitos · teléfono: 9 dígitos · gmail válido · peso y tamaño > 0 · campos obligatorios · máx. 100 caracteres. Los errores devuelven `400 { "message": "..." }`.

## Notas sobre el diagrama
- La tabla `record` se implementa como la clase `Registro` (evita choque con `java.lang.Record`); la tabla en BD sigue llamándose `record`.
- `document_number` y `phone` se guardan como texto (8 y 9 dígitos) para no perder ceros a la izquierda.
- `shipment` incluye `ubigeo_id` (FK a `ubigeo`), que el diagrama mostraba como relación.
- El frontend Angular usa estas mismas rutas (`API_URL = http://localhost:8080/api`).
