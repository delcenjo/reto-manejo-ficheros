package gregoriofer.local.controller;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import gregoriofer.local.service.CsvService;
import gregoriofer.local.service.JsonService;
import gregoriofer.local.service.RdfService;
import gregoriofer.local.service.XlsService;
import gregoriofer.local.service.XmlService;

@WebServlet("/ServletFich")
public class ServletFich extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	private String[] columnas = { "DATO1", "DATO2", "DATO3", "DATO4", "DATO5", "DATO6" };

	private final CsvService csvService = new CsvService();
	private final XlsService xlsService = new XlsService();
	private final JsonService jsonService = new JsonService();
	private final XmlService xmlService = new XmlService();
	private final RdfService rdfService = new RdfService();

    public ServletFich() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.sendRedirect("TratamientoFich.jsp");
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("text/html");
		
		String formato = request.getParameter("formato");
		String operacion = request.getParameter("operacion");

		if (formato == null || operacion == null) {
			request.setAttribute("mensajeError", "(*) Los campos no pueden estar vacios");
			request.getRequestDispatcher("TratamientoFich.jsp").forward(request, response);
			return;
		}

		String[] nuevosDatos = new String[6];
		if (operacion.equalsIgnoreCase("escritura")) {
			for (int i = 0; i < 6; i++) {
				String valor = request.getParameter("dato" + (i + 1));
				if (valor == null || valor.trim().isEmpty()) {
					request.setAttribute("mensajeError", "(*) Los campos no pueden estar vacios");
					request.getRequestDispatcher("TratamientoFich.jsp").forward(request, response);
					return;
				}
				nuevosDatos[i] = valor.trim();
			}
		}

		String rutaCarpeta = getServletContext().getRealPath("/ficheros");
		File carpeta = new File(rutaCarpeta);
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}
		File fichero = new File(carpeta, "datos." + formato.toLowerCase());

		try {
			if (operacion.equalsIgnoreCase("escritura")) {
				if (formato.equalsIgnoreCase("CSV")) {
					csvService.escribir(fichero, nuevosDatos, columnas);
				} else if (formato.equalsIgnoreCase("XLS")) {
					xlsService.escribir(fichero, nuevosDatos, columnas);
				} else if (formato.equalsIgnoreCase("JSON")) {
					jsonService.escribir(fichero, nuevosDatos, columnas);
				} else if (formato.equalsIgnoreCase("XML")) {
					xmlService.escribir(fichero, nuevosDatos, columnas);
				} else if (formato.equalsIgnoreCase("RDF")) {
					rdfService.escribir(fichero, nuevosDatos, columnas);
				}

				try {
					Desktop.getDesktop().open(fichero);
				} catch (Exception ex) {
					Runtime.getRuntime().exec("cmd /c start \"\" \"" + fichero.getAbsolutePath() + "\"");
				}
			}

			ArrayList<String[]> filas = new ArrayList<>();
			if (formato.equalsIgnoreCase("CSV")) {
				filas = csvService.leer(fichero);
			} else if (formato.equalsIgnoreCase("XLS")) {
				filas = xlsService.leer(fichero);
			} else if (formato.equalsIgnoreCase("JSON")) {
				filas = jsonService.leer(fichero, columnas);
			} else if (formato.equalsIgnoreCase("XML")) {
				filas = xmlService.leer(fichero, columnas);
			} else if (formato.equalsIgnoreCase("RDF")) {
				filas = rdfService.leer(fichero, columnas);
			}

			List<String> listaEncabezados = Arrays.asList(columnas);
			List<List<String>> datosTabla = new ArrayList<>();
			for (String[] fila : filas) {
				datosTabla.add(Arrays.asList(fila));
			}

			request.setAttribute("strEncabeado", listaEncabezados);
			request.setAttribute("datosTabla", datosTabla);
			request.setAttribute("encabezados", columnas);
			request.setAttribute("filas", filas);
			request.getRequestDispatcher("AccesoDatosA.jsp").forward(request, response);

		} catch (Exception e) {
			request.setAttribute("tipoError", e.getClass().getSimpleName() + ": " + e.getMessage());
			request.getRequestDispatcher("Error.jsp").forward(request, response);
		}
	}
}
