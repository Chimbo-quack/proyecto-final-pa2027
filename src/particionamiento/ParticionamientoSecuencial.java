package particionamiento;

import java.io.File;
import java.util.Scanner;

import interfaz.Particionamiento;
import utils.Consola;

//devuelve el path del archivo de salida
public class ParticionamientoSecuencial extends Particionamiento{
	Consola consola;
	
	public ParticionamientoSecuencial(Consola consola) {
		this.consola = consola;
	}
	
	public String iniciarParticionamiento() {
		String path;
        File archivoCsv;
        String salidaPath;
        
    	Scanner sc = new Scanner(System.in);
    	System.out.print("Ingresa el path del archivo: ");
    	path = sc.nextLine();
    	archivoCsv = new File(path);
        
        ProcesadorSecuencial procesador = new ProcesadorSecuencial();
        
        salidaPath = consola.iniciar(procesador, archivoCsv);
        return salidaPath;
	}
	
	public String iniciarParticionamiento(String path) {
        File archivoCsv;
        String salidaPath;
        
        archivoCsv = new File(path);
        
        ProcesadorSecuencial procesador = new ProcesadorSecuencial();
        consola.iniciar(procesador, archivoCsv);
        
        salidaPath = consola.iniciar(procesador, archivoCsv);
        return salidaPath;
	}
}
