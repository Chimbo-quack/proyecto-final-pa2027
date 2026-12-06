package concurrente;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import concurrente.Utils.Constants;
import interfaz.Particionamiento;

public class Starter extends Particionamiento {

    @Override
    public String iniciarParticionamiento() {
        // Se crea el pool y el logger se activa
        ExecutorService consumidores = Executors.newCachedThreadPool();
        Logger logger = Logger.getInstance();
        consumidores.execute(logger);
        File f1 = null;

        // Se obtiene la informacion del usuario
        try (BufferedReader scanner = new BufferedReader(new InputStreamReader(System.in))) {
            f1 = Rules.getFileFromUser(scanner);
            Rules.getRules(scanner);
        } catch (Exception e) {
            logger.info("Algo ha fallado al obtener la informacion del usuario -> " + e.getMessage());
        }

        // separa los archivos
        System.out.println("----- Separando Archivos -----");
        long inicio = System.currentTimeMillis();
        ReaderCsv.divideArchive(f1, consumidores);
        long end = System.currentTimeMillis();
        System.out.println("----- Archivos listos -----");
        System.out.println("Tiempo de ejecucion: " + (end - inicio));

        //une los archivos
        System.out.println("\n----- Juntando Archivos -----");
        long inicio2 = System.currentTimeMillis(); 
        AppendArchives.appendFiles();
        long end2 = System.currentTimeMillis();
        System.out.println("----- Archivo output listo -----");
        System.out.println("Tiempo de ejecucion: " + (end2 - inicio2));

        System.out.println("Tiempo Total: " + (end2 - inicio));
        logger.stopWritting();
        consumidores.shutdown();
        while (!consumidores.isTerminated()) {}
        System.out.println("Programa terminado");
        
        return Constants.OUTPUT_FILE + Constants.CSV_EXTENSION;
    }

    
}
