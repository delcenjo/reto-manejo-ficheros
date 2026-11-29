package gregoriofer.local.controller;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.Statement;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Servlet implementation class ServletFich
 */
@WebServlet("/ServletFich")
public class ServletFich extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	private String[] columnas = { "DATO1", "DATO2", "DATO3", "DATO4", "DATO5", "DATO6" };

    /**
     * @see HttpServlet#HttpServlet()
     */
    public ServletFich() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		
		response.setContentType("text/html");
		
		String formato = request.getParameter("formato");
		String operacion = request.getParameter("operacion");

		if (formato == null || operacion == null) {
			request.setAttribute("mensajeError", "(*) Los campos no pueden estar vacios");
			request.getRequestDispatcher("TratamientoFich.jsp").forward(request, response);
			return;
		}

		// Si ha marcado escritura comprobamos que ninguno de los 6 inputs venga vacio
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

		// Sacamos la ruta de la carpeta ficheros dentro de webapp y montamos el File segun el formato
		String rutaCarpeta = getServletContext().getRealPath("/ficheros");
		File carpeta = new File(rutaCarpeta);
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}
		File fichero = new File(carpeta, "datos." + formato.toLowerCase());

		try {
			// Si es escritura llamamos al metodo de guardar que toque y abrimos el archivo
			if (operacion.equalsIgnoreCase("escritura")) {
				if (formato.equalsIgnoreCase("CSV")) {
					escribirCSV(fichero, nuevosDatos);
				} else if (formato.equalsIgnoreCase("XLS")) {
					escribirXLS(fichero, nuevosDatos);
				} else if (formato.equalsIgnoreCase("JSON")) {
					escribirJSON(fichero, nuevosDatos);
				} else if (formato.equalsIgnoreCase("XML")) {
					escribirXML(fichero, nuevosDatos);
				} else if (formato.equalsIgnoreCase("RDF")) {
					escribirRDF(fichero, nuevosDatos);
				}

				// Abrimos el archivo en Windows para comprobar que se ha guardado el nuevo registro
				try {
					Desktop.getDesktop().open(fichero);
				} catch (Exception ex) {
					Runtime.getRuntime().exec("cmd /c start \"\" \"" + fichero.getAbsolutePath() + "\"");
				}
			}

			// Leemos los datos del fichero elegido para mostrarlos en la tabla de AccesoDatosA.jsp
			ArrayList<String[]> filas = new ArrayList<>();
			if (formato.equalsIgnoreCase("CSV")) {
				filas = leerCSV(fichero);
			} else if (formato.equalsIgnoreCase("XLS")) {
				filas = leerXLS(fichero);
			} else if (formato.equalsIgnoreCase("JSON")) {
				filas = leerJSON(fichero);
			} else if (formato.equalsIgnoreCase("XML")) {
				filas = leerXML(fichero);
			} else if (formato.equalsIgnoreCase("RDF")) {
				filas = leerRDF(fichero);
			}

			// Enviamos los encabezados y la lista de filas a la vista de resultados
			request.setAttribute("encabezados", columnas);
			request.setAttribute("filas", filas);
			request.getRequestDispatcher("AccesoDatosA.jsp").forward(request, response);

		} catch (Exception e) {
			// Si salta cualquier fallo al leer o escribir mandamos el tipo de error a Error.jsp
			request.setAttribute("tipoError", e.getClass().getSimpleName() + ": " + e.getMessage());
			request.getRequestDispatcher("Error.jsp").forward(request, response);
		}
	}

	// Leer el CSV linea a linea separando los campos por punto y coma
	private ArrayList<String[]> leerCSV(File fichero) throws Exception {
		ArrayList<String[]> filas = new ArrayList<>();
		BufferedReader br = new BufferedReader(new FileReader(fichero));
		String linea = br.readLine(); // Leemos la primera linea aparte para saltarnos la cabecera

		while ((linea = br.readLine()) != null) {
			if (!linea.trim().isEmpty()) {
				filas.add(linea.split(";"));
			}
		}
		br.close();
		return filas;
	}

	// Escribir una linea nueva al final del CSV usando true en el FileWriter para no borrar lo anterior
	private void escribirCSV(File fichero, String[] datos) throws Exception {
		boolean existe = fichero.exists() && fichero.length() > 0;
		BufferedWriter bw = new BufferedWriter(new FileWriter(fichero, true));

		if (!existe) {
			bw.write(String.join(";", columnas));
			bw.newLine();
		}
		bw.write(String.join(";", datos));
		bw.newLine();
		bw.close();
	}

	// Leer las filas y celdas del archivo Excel .xls con POI
	private ArrayList<String[]> leerXLS(File fichero) throws Exception {
		ArrayList<String[]> filas = new ArrayList<>();
		FileInputStream fis = new FileInputStream(fichero);
		HSSFWorkbook libro = new HSSFWorkbook(fis);
		HSSFSheet hoja = libro.getSheetAt(0);

		// Empezamos en la fila 1 porque la 0 son los nombres de las columnas
		for (int i = 1; i <= hoja.getLastRowNum(); i++) {
			HSSFRow filaExcel = hoja.getRow(i);
			if (filaExcel != null) {
				String[] datosFila = new String[6];
				for (int j = 0; j < 6; j++) {
					if (filaExcel.getCell(j) != null) {
						datosFila[j] = filaExcel.getCell(j).toString();
					} else {
						datosFila[j] = "";
					}
				}
				filas.add(datosFila);
			}
		}
		libro.close();
		fis.close();
		return filas;
	}

	// Guardar una fila nueva al final de la primera hoja del Excel .xls
	private void escribirXLS(File fichero, String[] datos) throws Exception {
		HSSFWorkbook libro;
		HSSFSheet hoja;

		if (fichero.exists() && fichero.length() > 0) {
			FileInputStream fis = new FileInputStream(fichero);
			libro = new HSSFWorkbook(fis);
			fis.close();
			hoja = libro.getSheetAt(0);
		} else {
			// Si el excel aun no existe creamos el libro, la hoja y la fila 0 con las cabeceras
			libro = new HSSFWorkbook();
			hoja = libro.createSheet("Datos");
			HSSFRow cabecera = hoja.createRow(0);
			for (int i = 0; i < 6; i++) {
				cabecera.createCell(i).setCellValue(columnas[i]);
			}
		}

		HSSFRow nuevaFila = hoja.createRow(hoja.getLastRowNum() + 1);
		for (int i = 0; i < 6; i++) {
			nuevaFila.createCell(i).setCellValue(datos[i]);
		}

		FileOutputStream fos = new FileOutputStream(fichero);
		libro.write(fos);
		fos.close();
		libro.close();
	}

	// Leer el array de objetos del JSON con la libreria Gson
	private ArrayList<String[]> leerJSON(File fichero) throws Exception {
		ArrayList<String[]> filas = new ArrayList<>();
		FileReader fr = new FileReader(fichero);
		JsonArray array = JsonParser.parseReader(fr).getAsJsonArray();
		fr.close();

		for (int i = 0; i < array.size(); i++) {
			JsonObject obj = array.get(i).getAsJsonObject();
			String[] datosFila = new String[6];
			for (int j = 0; j < 6; j++) {
				if (obj.get(columnas[j]) != null) {
					datosFila[j] = obj.get(columnas[j]).getAsString();
				} else {
					datosFila[j] = "";
				}
			}
			filas.add(datosFila);
		}
		return filas;
	}

	// Anadir un objeto nuevo al array del JSON y volver a guardar el archivo formateado
	private void escribirJSON(File fichero, String[] datos) throws Exception {
		JsonArray array;
		if (fichero.exists() && fichero.length() > 0) {
			FileReader fr = new FileReader(fichero);
			array = JsonParser.parseReader(fr).getAsJsonArray();
			fr.close();
		} else {
			array = new JsonArray();
		}

		JsonObject nuevo = new JsonObject();
		for (int i = 0; i < 6; i++) {
			nuevo.addProperty(columnas[i], datos[i]);
		}
		array.add(nuevo);

		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		FileWriter fw = new FileWriter(fichero);
		gson.toJson(array, fw);
		fw.close();
	}

	// Leer el XML con DOM buscando cada etiqueta <registro> y sacando sus 6 etiquetas hijas
	private ArrayList<String[]> leerXML(File fichero) throws Exception {
		ArrayList<String[]> filas = new ArrayList<>();
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.parse(fichero);

		NodeList listaRegistros = doc.getElementsByTagName("registro");
		for (int i = 0; i < listaRegistros.getLength(); i++) {
			Element reg = (Element) listaRegistros.item(i);
			String[] datosFila = new String[6];
			for (int j = 0; j < 6; j++) {
				NodeList nodoCampo = reg.getElementsByTagName(columnas[j]);
				if (nodoCampo.getLength() > 0) {
					datosFila[j] = nodoCampo.item(0).getTextContent();
				} else {
					datosFila[j] = "";
				}
			}
			filas.add(datosFila);
		}
		return filas;
	}

	// Escribir en el XML con DOM creando un nodo <registro> nuevo dentro de la etiqueta raiz
	private void escribirXML(File fichero, String[] datos) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc;
		Element raiz;

		if (fichero.exists() && fichero.length() > 0) {
			doc = db.parse(fichero);
			raiz = doc.getDocumentElement();
		} else {
			doc = db.newDocument();
			raiz = doc.createElement("registros");
			doc.appendChild(raiz);
		}

		Element nuevoReg = doc.createElement("registro");
		for (int i = 0; i < 6; i++) {
			Element campo = doc.createElement(columnas[i]);
			campo.setTextContent(datos[i]);
			nuevoReg.appendChild(campo);
		}
		raiz.appendChild(nuevoReg);

		Transformer tf = TransformerFactory.newInstance().newTransformer();
		tf.setOutputProperty(OutputKeys.INDENT, "yes");
		tf.transform(new DOMSource(doc), new StreamResult(fichero));
	}

	// Leer el fichero RDF recorriendo los recursos guardados en el modelo de Jena
	private ArrayList<String[]> leerRDF(File fichero) throws Exception {
		if (!fichero.exists()) {
			throw new FileNotFoundException("No existe el archivo RDF");
		}
		ArrayList<String[]> filas = new ArrayList<>();
		String ns = "http://datos.gob.es/ods/";

		Model modelo = ModelFactory.createDefaultModel();
		FileInputStream fis = new FileInputStream(fichero);
		modelo.read(fis, null, "RDF/XML");
		fis.close();

		ResIterator iter = modelo.listSubjects();
		while (iter.hasNext()) {
			Resource recurso = iter.nextResource();
			String[] datosFila = new String[6];
			for (int i = 0; i < 6; i++) {
				Property prop = modelo.createProperty(ns, columnas[i]);
				Statement st = recurso.getProperty(prop);
				if (st != null) {
					datosFila[i] = st.getString();
				} else {
					datosFila[i] = "";
				}
			}
			filas.add(datosFila);
		}
		return filas;
	}

	// Escribir un recurso nuevo en el fichero RDF con sus 6 propiedades
	private void escribirRDF(File fichero, String[] datos) throws Exception {
		String ns = "http://datos.gob.es/ods/";
		Model modelo = ModelFactory.createDefaultModel();

		if (fichero.exists() && fichero.length() > 0) {
			FileInputStream fis = new FileInputStream(fichero);
			modelo.read(fis, null, "RDF/XML");
			fis.close();
		} else {
			modelo.setNsPrefix("ods", ns);
		}

		Resource nuevoRecurso = modelo.createResource(ns + "registro_" + System.currentTimeMillis());
		for (int i = 0; i < 6; i++) {
			Property prop = modelo.createProperty(ns, columnas[i]);
			nuevoRecurso.addProperty(prop, datos[i]);
		}

		FileOutputStream fos = new FileOutputStream(fichero);
		modelo.write(fos, "RDF/XML");
		fos.close();
	}
    
}
