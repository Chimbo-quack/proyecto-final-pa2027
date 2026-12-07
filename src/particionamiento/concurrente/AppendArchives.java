package particionamiento.concurrente;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import utils.Constants;

public class AppendArchives {
    private AppendArchives() {}

    public static void appendFiles() {
        Logger logger = Logger.getInstance();

        File dir = new File(Constants.TEMP_DIRECTORY);
        File output = new File(Constants.OUTPUT_FILE + Constants.CSV_EXTENSION);

        // horrible, se cambiará
        try (BufferedWriter archiveDes = new BufferedWriter(new FileWriter(output))) {
            if (Rules.hasHeaders()) {
               archiveDes.write(Rules.getHeaders());
            }
            for (File file : dir.listFiles()) {
                try (BufferedReader temp = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = temp.readLine()) != null) {
                        archiveDes.write(line + "\n");
                    }
                } catch (Exception e) {
                    logger.info("AppendArchives - Falló lectura " + e.getMessage());
                }
                cleanTemp(file);
            }
        } catch (Exception e) {
            logger.info("AppendArchives - Falla en la escritura del output con mensaje " + e.getMessage());
        }
        cleanTempDir();
    }

    private static void cleanTempDir() {
        try {
            Files.deleteIfExists(Paths.get(Constants.TEMP_DIRECTORY));
        } catch (IOException e) {
            Logger.getInstance().info("AppendArchives - Error al eliminar la carpeta: " + e.getMessage());
        }
    }

    private static void cleanTemp(File file) {
        Logger logger = Logger.getInstance();
        try {
            file.delete();
        } catch (Exception e) {
            logger.info("AppendArchives - No se dejó borrar :(");
        }
    }
}
