package interfaz;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.Scanner;

import analisis.datos.AnalizadorDatosSecuencial;
import particionamiento.Consola;
import particionamiento.CsvException;
import particionamiento.ParticionamientoSecuencial;
import particionamiento.concurrente.Starter;
import utils.ArchivoManejador;
import utils.Cronometro;

public class Menu {
	public static void main(String args[]) {
		Consola consola = new Consola();
		Scanner sc = new Scanner(System.in);
		Particionamiento particionamiento;
		AnalizadorDatosSecuencial a;
		
		System.out.print("Ingresa el modo: \n"
				+ "1. Secuencial \n"
				+ "2. Concurrente \n");
		
		int modo = sc.nextInt();
		while (true) {
			if(modo == 1) {
				particionamiento = new ParticionamientoSecuencial(consola);
				break;
			}else if(modo == 2) {
				particionamiento = new Starter();
				break;
			}else{
				System.out.print("Modo no valido");
			}
		}
		
		
		String salidaPath;
		ArchivoManejador archivom = new ArchivoManejador();
		
		salidaPath = particionamiento.iniciarParticionamiento();
		
		if(salidaPath != null) {
			File f = new File(salidaPath);
						
			try {
				String encabezados[] = archivom.leerEncabezado(f);
				consola.mostrarColumnas(encabezados);
				
				System.out.print("Ingresa la columna para obtener estadisticas:");
				int col = sc.nextInt();
				if(modo == 1) {
					a = new AnalizadorDatosSecuencial(salidaPath);
				}else {
					a = new AnalizadorDatosSecuencial(salidaPath);
				}
				//Instant inicio = Cronometro.iniciarCronometro();
				a.calcularEstadisticas(col - 1);
				
			} catch (IOException | CsvException e) {
				// TODO Auto-generated catch block
				System.out.println("Error al leer el archivo de salida");
			}catch(IndexOutOfBoundsException e) {
				System.out.println("La columna ingresada no es valida");
			}
			sc.close();
			//Cronometro.detenerCronometro(inicio);
		}
	}
}
