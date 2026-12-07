package particionamiento;

import java.io.File;
import java.util.Scanner;

import utils.Consola;

public class Main {

    public static void main(String[] args) {
    	String path;
        File archivoCsv;
        
        if(args.length > 0) {
        	archivoCsv = new File(args[0]);
        }else {
        	Scanner sc = new Scanner(System.in);
        	System.out.print("Ingresa el path del archivo: ");
        	path = sc.nextLine();
        	archivoCsv = new File(path);
        }
        
        ProcesadorSecuencial procesador = new ProcesadorSecuencial();
        Consola consola = new Consola();
        consola.iniciar(procesador, archivoCsv);
    }
}
