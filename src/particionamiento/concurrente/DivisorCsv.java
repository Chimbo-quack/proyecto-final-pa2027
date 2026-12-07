package particionamiento.concurrente;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.ArrayBlockingQueue;

import utils.Constants;

public class DivisorCsv implements Runnable{
    
    private ArrayBlockingQueue<String> almacenTemporal;
    private String archiveName;
    private boolean stop;
    private boolean isItOver;
    private Logger logger;

    public DivisorCsv(int size, int position) {
        almacenTemporal = new ArrayBlockingQueue<>(size);
        this.archiveName = Constants.TEMP_ARCHIVE + position + Constants.CSV_EXTENSION;
        logger = Logger.getInstance();
    }

    public void insertLine(String line) {
        almacenTemporal.offer(line);
    }

    public void stopWritting() {
        this.stop = true;
    }

    public boolean getIsItOver() {
        return this.isItOver;
    }

    @Override
    public void run() {
        isItOver = false;
        File file = new File(archiveName);
        try (BufferedWriter archiveDes = new BufferedWriter(new FileWriter(file))) {
            while(!stop || !this.almacenTemporal.isEmpty()) {
                getFromQueueAndInsert(archiveDes);
               try {
                    Thread.sleep(50);
                } catch (Exception e) {
                    System.out.println("Me despertaron >:(");
                }
            }
        } catch (Exception e) {
            logger.info("Falla en la escritura del temporal [" + archiveName + "] con mensaje " + e.getMessage());
        } finally {
            System.out.println("Terminó --> " + archiveName);
        }
        isItOver = true;
    }

    private void getFromQueueAndInsert(BufferedWriter archiveDes) throws IOException {
        while (!this.almacenTemporal.isEmpty()) {
            String value = almacenTemporal.remove();
            String[] arr = value.split(",");
            try {
                if (!Rules.applyRule(arr)) continue;
                value = Rules.selectColumns(value, arr);
            } catch (Exception e) {
                logger.info("Error al procesar [" + value +"] mensaje -> " + e.getMessage());
                continue;
            }
            archiveDes.write(value);
        }
    }




}
