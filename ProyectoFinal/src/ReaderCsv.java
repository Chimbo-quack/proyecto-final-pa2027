import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReaderCsv {

    public static void divideArchive(String route, String name) {
        File f1 = new File(route,name);
        int CPUs = Runtime.getRuntime().availableProcessors();
        ExecutorService consumidores = Executors.newCachedThreadPool();
        ArrayList<DivisorCsv> divisorCsvs = createDividers(CPUs);
        executeDividers(divisorCsvs, consumidores);
        
        try (BufferedReader archivoOrigen = new BufferedReader(new FileReader(f1))) {
            String linea = null;
            int i = 0;
            while((linea = archivoOrigen.readLine()) != null) {
                if (i == CPUs) i = 0;
                divisorCsvs.get(i++).insertLine(linea);
            } 
        } catch (Exception e){
            System.out.println("Algo falló " + e.getMessage());
        } finally {
            stopDivisors(divisorCsvs);
        }
        checkIfWrittingFinished(divisorCsvs);
        consumidores.shutdown();
        while (!consumidores.isTerminated()) {}
        System.out.println("Terminated");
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
