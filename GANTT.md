# Diagrama de Gantt - Reto Manejo de Ficheros

## Miembros del equipo

- José Miguel del Río (`delcenjo`)
- Diego Pintado (`DiegoPintadoGento`)
- David Llorca (`Dllorcal`)
- David García (`D1234LOL`)
- Arancha

## Reparto de tareas, duración y estado

| Tarea | Responsable | Rama | Inicio | Fin | Duración | ¿Realizada correctamente? | Estado |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- | :--- |
| Inicialización del repo, Maven (`pom.xml`, `.gitignore`, `.gitattributes`) y estructura base de paquetes/servicios (aportación menor respecto al peso funcional de la app) | José Miguel del Río | `main` / `trabajo-delcenjo` | 25/11/2026 | 26/11/2026 | 2 días | Parcialmente (base inicial creada, aunque la lógica final se centralizó en el servlet) | Completada y mergeada en `main` |
| Formulario principal `TratamientoFich.jsp` (formato, lectura/escritura y campos `DATO1`–`DATO6`) | Diego Pintado | `Diego` | 25/11/2026 | 25/11/2026 | 1 día | Sí | Completada en rama (pendiente de merge) |
| Controlador `ServletFich.java` (lectura/escritura CSV, XML, JSON, XLS, RDF, validaciones y dependencias Maven) | David Llorca | `DavidLl` | 25/11/2026 | 29/11/2026 | 5 días | Sí (pendiente de unificar dependencias e integrar) | Completada en rama (pendiente de merge) |
| Vista de resultados `AccesoDatosA.jsp` (tabla dinámica, escape HTML y control de nulos) | David García | `david-gg` | 25/11/2026 | 29/11/2026 | 5 días | Sí | Completada en rama (pendiente de merge) |
| Vista de errores `Error.jsp` | Arancha | — | 30/11/2026 | — | En curso | Pendiente | Pendiente |
| Integración de ramas en `main`, ficheros ODS, estilos CSS y pruebas finales | Todo el equipo | `main` | 30/11/2026 | — | En curso | Pendiente | Pendiente |

## Diagrama de Gantt

| Tarea / Miembro | 25 Nov | 26 Nov | 27 Nov | 28 Nov | 29 Nov | 30 Nov+ |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| Repo, Maven y base inicial (José Miguel — menor carga) | ████ | ▓ | | | | |
| Formulario `TratamientoFich.jsp` (Diego) | ████ | | | | | |
| `ServletFich.java` + `pom.xml` (David Llorca) | ████ | ░░░░ | ░░░░ | ░░░░ | ████ | |
| Vista `AccesoDatosA.jsp` (David García) | ████ | ░░░░ | ░░░░ | ░░░░ | ████ | |
| Vista `Error.jsp` (Arancha) | | | | | | ░░░░ |
| Integración, datos ODS y pruebas (Equipo) | | | | | | ░░░░ |

- `████` Trabajo activo
- `▓` Merge a `main`
- `░░░░` En curso / pendiente

## Dificultades encontradas

1. **Ramas sin integrar en `main`:** Solo `trabajo-delcenjo` está mergeada en `main`; `Diego`, `DavidLl` y `david-gg` siguen separadas.
2. **Duplicidad entre Servlet y Servicios:** La estructura inicial separaba la lógica en `*Service.java` y `Registro.java`, mientras que `ServletFich.java` implementa directamente toda la lectura y escritura sin usar los servicios.
3. **Dependencias y versiones:** `DavidLl/pom.xml` incluye `poi` (`HSSFWorkbook` para `.xls`) mientras `XlsService.java` usa `XSSFWorkbook` (`.xlsx`, requiere `poi-ooxml`). El proyecto usa `javax.servlet` (Tomcat 9), distinto de `jakarta.servlet` (Tomcat 10/11).
4. **Nombres de atributos:** En `AccesoDatosA.jsp` se esperan `strEncabeado` y `datosTabla`, que deben coincidir con los enviados desde `ServletFich.java`.
5. **Pendientes de cierre:** Falta `Error.jsp` (Arancha), los ficheros de datos abiertos ODS en `src/main/resources/data/` y los estilos en `css/estilos.css`.
