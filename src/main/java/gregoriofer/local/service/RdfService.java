package gregoriofer.local.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.ArrayList;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.Statement;

public class RdfService {

    private final String ns = "http://datos.gob.es/ods/";

    public ArrayList<String[]> leer(File fichero, String[] columnas) throws Exception {
        if (!fichero.exists()) {
            throw new FileNotFoundException("No existe el archivo RDF");
        }
        ArrayList<String[]> filas = new ArrayList<>();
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

    public void escribir(File fichero, String[] datos, String[] columnas) throws Exception {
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
