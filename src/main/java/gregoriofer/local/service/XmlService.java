package gregoriofer.local.service;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class XmlService {

    public ArrayList<String[]> leer(File fichero, String[] columnas) throws Exception {
        if (!fichero.exists()) {
            throw new FileNotFoundException("No existe el archivo XML");
        }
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

    public void escribir(File fichero, String[] datos, String[] columnas) throws Exception {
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
}
