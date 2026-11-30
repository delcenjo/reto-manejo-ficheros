package gregoriofer.local.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;

public class CsvService {

    public ArrayList<String[]> leer(File fichero) throws Exception {
        if (!fichero.exists()) {
            throw new FileNotFoundException("No existe el archivo CSV");
        }
        ArrayList<String[]> filas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
            String linea = br.readLine();
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    filas.add(linea.split(";"));
                }
            }
        }
        return filas;
    }

    public void escribir(File fichero, String[] datos, String[] columnas) throws Exception {
        boolean existe = fichero.exists() && fichero.length() > 0;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero, true))) {
            if (!existe) {
                bw.write(String.join(";", columnas));
                bw.newLine();
            }
            bw.write(String.join(";", datos));
            bw.newLine();
        }
    }
}
