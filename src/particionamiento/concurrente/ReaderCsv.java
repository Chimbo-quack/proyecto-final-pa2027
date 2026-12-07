package particionamiento.concurrente;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

import utils.Constants;

public class ReaderCsv {

    public static void divideArchive(File f1,ExecutorService consumidores) {
        if (f1 == null) return;
        Logger logger = Logger.getInstance();
        int CPUs = Runtime.getRuntime().availableProcessors();
        System.out.println("CPUs disponibles --> " + CPUs);

        // se crea el folder temporal
        createDirectoryTemp();
        
        ArrayList<DivisorCsv> divisorCsvs = createDividers(CPUs);
        executeDividers(divisorCsvs, consumidores);
        
        // Lee el archivo y divide las filas a los hilos apropiadamente
        try (BufferedReader archivoOrigen = new BufferedReader(new FileReader(f1))) {
            String linea = null;
            int i = 0;
            // se salta una linea
            if (Rules.hasHeaders()) {
                linea = archivoOrigen.readLine();
            }
            while((linea = archivoOrigen.readLine()) != null) {
                if (i == CPUs) i = 0;
                divisorCsvs.get(i++).insertLine(linea);
            }
        } catch (Exception e){
            logger.info("ReaderCsv Algo falló " + e.getMessage());
        } finally {
            stopDivisors(divisorCsvs);
        }

        checkIfWrittingFinished(divisorCsvs);
    }

    private static void createDirectoryTemp() {
        try {
            Files.createDirectories(Paths.get(Constants.TEMP_DIRECTORY));
        } catch (IOException e) {
            Logger.getInstance().info("ReaderCsv - Error al crear la carpeta: " + e.getMessage());
        }
    }

    private static void checkIfWrittingFinished(ArrayList<DivisorCsv> divisorCsvs) {
        boolean isItOver = false;
        while(!isItOver) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.out.println("Falló al esperar");
            }
            boolean testing = true;
            for (DivisorCsv divisorCsv : divisorCsvs) {
                testing = testing && divisorCsv.getIsItOver();
            }
            isItOver = testing;
        }
    }

    private static void stopDivisors(ArrayList<DivisorCsv> divisorCsvs) {
        for (DivisorCsv divisorCsv : divisorCsvs) {
            divisorCsv.stopWritting();
        }  
    }

    private static void executeDividers(List<DivisorCsv> divisorCsvs,  ExecutorService consumidores) {
        for (DivisorCsv divisorCsv : divisorCsvs) {
            consumidores.execute(divisorCsv);
        }  
    }

    private static ArrayList<DivisorCsv> createDividers(int CPUs) {
        ArrayList<DivisorCsv> dividers = new ArrayList<>(CPUs);
        int size = CPUs * 40000;
        for (int i = 0; i < CPUs; i++) {
            dividers.add(new DivisorCsv(size, i));
        }
        return dividers;
    }

    
}
