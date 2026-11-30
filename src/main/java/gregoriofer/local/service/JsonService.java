package gregoriofer.local.service;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class JsonService {

    public ArrayList<String[]> leer(File fichero, String[] columnas) throws Exception {
        if (!fichero.exists()) {
            throw new FileNotFoundException("No existe el archivo JSON");
        }
        ArrayList<String[]> filas = new ArrayList<>();
        JsonArray array;
        try (FileReader fr = new FileReader(fichero)) {
            array = JsonParser.parseReader(fr).getAsJsonArray();
        }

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

    public void escribir(File fichero, String[] datos, String[] columnas) throws Exception {
        JsonArray array;
        if (fichero.exists() && fichero.length() > 0) {
            try (FileReader fr = new FileReader(fichero)) {
                array = JsonParser.parseReader(fr).getAsJsonArray();
            }
        } else {
            array = new JsonArray();
        }

        JsonObject nuevo = new JsonObject();
        for (int i = 0; i < 6; i++) {
            nuevo.addProperty(columnas[i], datos[i]);
        }
        array.add(nuevo);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter fw = new FileWriter(fichero)) {
            gson.toJson(array, fw);
        }
    }
}
