import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.ArrayBlockingQueue;

import Utils.Constants;

public class DivisorCsv implements Runnable{
    
    private ArrayBlockingQueue<String> almacenTemporal;
    private String archiveName;
    private boolean stop;
    private boolean isItOver;
    public static String reglas;

    public DivisorCsv(int size, int position) {
        almacenTemporal = new ArrayBlockingQueue<>(size);
        this.archiveName = Constants.TEMP_ARCHIVE + position + Constants.CSV_EXTENSION;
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
                //Thread.sleep(100);
            }
        } catch (Exception e) {
            System.out.println("Falla en la escritura del temporal [" + archiveName + "] con mensaje " + e.getMessage());
        } finally {
            System.out.println("Terminó --> " + archiveName);
        }
        isItOver = true;
    }

    private void getFromQueueAndInsert(BufferedWriter archiveDes) throws IOException {
        while (!this.almacenTemporal.isEmpty()) {
            String value = almacenTemporal.remove();
            // se debe agregar logica de seleccion
            archiveDes.write(value + "\n");
        }
    }




}
