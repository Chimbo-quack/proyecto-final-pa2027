import java.io.File;

public class Starter {
    public static void main(String ...args) {
        String rutaAbsoluta ="D://archive/";
        String nombreArchivo1 = "train.csv"; //"Parking_Transactions.csv"

        File f1 = new File(rutaAbsoluta,nombreArchivo1);
        int CPUs = Runtime.getRuntime().availableProcessors();
        long tamaño = 0;
        System.out.println("Available CPUs --> " + CPUs);
        long inicio = System.currentTimeMillis();
        if (f1.exists() && f1.isFile()) {
            tamaño =  f1.length();
        }
        System.out.println("Tamaño en kilobytes "+ (tamaño));

        if (!f1.exists()) {
            throw new IllegalArgumentException("No archivo");
        }

        ReaderCsv.divideArchive(rutaAbsoluta, nombreArchivo1);

        long end = System.currentTimeMillis();

        System.out.println("Tiempo de ejecucion: " + (end - inicio));

    }
}
