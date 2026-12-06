package particionamiento;

import java.io.File;

public class Main {

    public static void main(String[] args) {
        File archivoCsv = (args.length > 0) ? new File(args[0]) : null;
        ProcesadorSecuencial procesador = new ProcesadorSecuencial();
        Consola consola = new Consola();
        consola.iniciar(procesador, archivoCsv);
    }
}
