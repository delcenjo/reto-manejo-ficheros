# Diagrama de Gantt - Reto Manejo de Ficheros

## Miembros del equipo

- Diego Pintado (`DiegoPintadoGento`)
- José Miguel del Río (`delcenjo`)
- David Llorca (`Dllorcal`)
- David García (`D1234LOL`)
- Arancha

## Reparto de tareas, duración y estado

| Tarea | Responsable | Rama | Inicio | Fin | Duración | ¿Realizada correctamente? | Estado |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- | :--- |
| Formulario principal `TratamientoFich.jsp` (formato, lectura/escritura y campos `DATO1`–`DATO6`) | Diego Pintado | `Diego` | 25/11/2026 | 26/11/2026 | 2 días | Sí | Completada |
| Configuración base del repositorio, corrección de errores de integración y diagrama de Gantt | José Miguel del Río | `main` / `trabajo-delcenjo` | 25/11/2026 | 26/11/2026 | 2 días | Sí | Completada |
| Controlador `ServletFich.java` y servicios de ficheros (CSV, XML, JSON, XLS, RDF) | David Llorca | `DavidLl` | 27/11/2026 | 28/11/2026 | 2 días | Sí | Completada |
| Vista de resultados `AccesoDatosA.jsp` (tabla dinámica, escape HTML y control de nulos) | David García | `david-gg` | 27/11/2026 | 28/11/2026 | 2 días | Sí | Completada |
| Vista de errores `Error.jsp` | Arancha | `arancha` | 29/11/2026 | 30/11/2026 | 2 días | Sí | Completada |
| Integración de ramas en `main`, datos ODS y pruebas finales | Todo el equipo | `main` | 29/11/2026 | 30/11/2026 | 2 días | Sí | Completada |

## Diagrama de Gantt

![Diagrama de Gantt](diagrama_gantt.png)

| Tarea / Miembro | 25 Nov | 26 Nov | 27 Nov | 28 Nov | 29 Nov | 30 Nov |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| Formulario `TratamientoFich.jsp` (Diego) | ████ | ████ | | | | |
| Configuración, corrección errores y Gantt (José Miguel) | ████ | ████ | | | | |
| `ServletFich.java` y servicios ficheros (David Llorca) | | | ████ | ████ | | |
| Vista `AccesoDatosA.jsp` (David García) | | | ████ | ████ | | |
| Vista `Error.jsp` (Arancha) | | | | | ████ | ████ |
| Integración, datos ODS y pruebas (Equipo) | | | | | ████ | ████ |

## Dificultades encontradas

1. **Dependencias y compatibilidad de librerías:** Ajuste de dependencias en `pom.xml` para Apache POI, Gson y Apache Jena junto con la compatibilidad de `jakarta.servlet` en Tomcat 11.
2. **Coordinación entre Servlet y JSPs:** Unificación de nombres de parámetros y atributos (`strEncabeado`, `datosTabla`, `mensajeError`) entre `TratamientoFich.jsp`, `ServletFich.java` y `AccesoDatosA.jsp`.
3. **Gestión de rutas y formatos de ficheros:** Normalización de lectura y escritura en los 5 formatos (CSV, XML DOM, JSON, XLS y RDF) con datos abiertos sobre ODS.
4. **Resolución de conflictos al integrar ramas:** Unificación de los cambios de las ramas individuales en `main` tras completar cada módulo.
