package particionamiento;

import java.io.File;

public class ConsultaCsv {

    private final File archivoEntrada;
    private final File archivoSalida;
    private final File archivoLogErrores;
    private final int[] columnas;
    private final boolean todasLasColumnas;
    private final Filtro filtro;

    public ConsultaCsv(File archivoEntrada,
                       File archivoSalida,
                       File archivoLogErrores,
                       int[] columnas,
                       boolean todasLasColumnas,
                       Filtro filtro) {
        this.archivoEntrada = archivoEntrada;
        this.archivoSalida = archivoSalida;
        this.archivoLogErrores = archivoLogErrores;
        this.todasLasColumnas = todasLasColumnas;
        if (todasLasColumnas) {
            this.columnas = new int[0];
        } else {
            this.columnas = new int[columnas.length];
            System.arraycopy(columnas, 0, this.columnas, 0, columnas.length);
        }
        this.filtro = filtro;
    }

    public File getArchivoEntrada() {
        return archivoEntrada;
    }

    public File getArchivoSalida() {
        return archivoSalida;
    }

    public File getArchivoLogErrores() {
        return archivoLogErrores;
    }

    public int[] getColumnas() {
        int[] copia = new int[columnas.length];
        System.arraycopy(columnas, 0, copia, 0, columnas.length);
        return copia;
    }

    public boolean isTodasLasColumnas() {
        return todasLasColumnas;
    }

    public Filtro getFiltro() {
        return filtro;
    }
}
