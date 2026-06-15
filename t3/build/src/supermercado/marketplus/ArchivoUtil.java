/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package supermercado.marketplus;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
/**
 *
 * @author User
 */
public class ArchivoUtil {
    // Guarda texto en un archivo
    public static void guardarTexto(String nombreArchivo, String contenido) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(nombreArchivo));
            bw.write(contenido);
            bw.close();
            System.out.println("Archivo guardado: " + nombreArchivo);
        } catch (IOException e) {
            System.out.println("Error al guardar archivo.");
        }
    }
}
