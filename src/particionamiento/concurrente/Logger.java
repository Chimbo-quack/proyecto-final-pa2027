package particionamiento.concurrente;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.Instant;
import java.util.concurrent.ArrayBlockingQueue;

import utils.Constants;

public class Logger implements Runnable {
    
    private static Logger logger;
    private boolean stop;
    private ArrayBlockingQueue<String> almacenTemporal;
    private File file;
    private boolean isItOver;

    private Logger() {
        file = new File(Constants.LOG_ARCHIVE + Constants.TXT_EXTENSION);
        stop = false;
        almacenTemporal = new ArrayBlockingQueue<>(Runtime.getRuntime().availableProcessors() * 40000);
        isItOver = false;
    }

    public static Logger getInstance() {
        if (logger == null) {
            logger = new Logger();
        }
        return logger;
    }

    public void info(String msg) {
        insertLine(Instant.now() + " : " + msg);
    }

    private void insertLine(String line) {
        almacenTemporal.offer(line);
    } 

    @Override
    public void run() {
        try (BufferedWriter archiveDes = new BufferedWriter(new FileWriter(file, true))) {
            while(!stop || !this.almacenTemporal.isEmpty()) {
                try {
                    Thread.sleep(30);
                } catch (Exception e) {
                    System.out.println("Me despertaron >:(");
                }
                while (!this.almacenTemporal.isEmpty()) {
                    String value = almacenTemporal.remove();
                    archiveDes.write(value + "\n");
                }
            }
        } catch (Exception e) {
            System.out.println("Falla al escribir en el logger x_x con mensaje " + e.getMessage());
        } finally {
            System.out.println("Terminó --> " + Constants.LOG_ARCHIVE);
            isItOver = true;
        }
    }

    public void stopWritting() {
        this.stop = true;
    }

    public boolean getIsItOver() {
        return this.isItOver;
    }




}
