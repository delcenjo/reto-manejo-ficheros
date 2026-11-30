package gregoriofer.local.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.ArrayList;

import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

public class XlsService {

    public ArrayList<String[]> leer(File fichero) throws Exception {
        if (!fichero.exists()) {
            throw new FileNotFoundException("No existe el archivo XLS");
        }
        ArrayList<String[]> filas = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(fichero);
             HSSFWorkbook libro = new HSSFWorkbook(fis)) {
            HSSFSheet hoja = libro.getSheetAt(0);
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
        }
        return filas;
    }

    public void escribir(File fichero, String[] datos, String[] columnas) throws Exception {
        HSSFWorkbook libro;
        HSSFSheet hoja;

        if (fichero.exists() && fichero.length() > 0) {
            try (FileInputStream fis = new FileInputStream(fichero)) {
                libro = new HSSFWorkbook(fis);
            }
            hoja = libro.getSheetAt(0);
        } else {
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

        try (FileOutputStream fos = new FileOutputStream(fichero)) {
            libro.write(fos);
        }
        libro.close();
    }
}
