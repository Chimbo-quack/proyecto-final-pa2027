package particionamiento;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class ProcesadorSecuencial {

    private static final int TAMANO_BUFFER = 1 << 16; // 64 KB
    private static final long INTERVALO_PROGRESO = 5_000_000L;
    private static final char SEPARADOR = ',';

    public String[] leerEncabezado(File archivo) throws IOException, CsvException {
        try (BufferedReader lector = abrirLector(archivo)) {
            String primera = lector.readLine();
            if (primera == null || primera.trim().isEmpty()) {
                throw new CsvException("El archivo CSV esta vacio.");
            }
            return parsearEncabezado(primera, SEPARADOR);
        }
    }

    public Resultado procesar(ConsultaCsv consulta) throws IOException, CsvException {
        validarArchivosDistintos(consulta);
        asegurarDirectorio(consulta.getArchivoSalida());
        asegurarDirectorio(consulta.getArchivoLogErrores());

        char separador = SEPARADOR;
        int[] columnas = consulta.getColumnas();
        boolean todas = consulta.isTodasLasColumnas();
        Filtro filtro = consulta.getFiltro();

        long lineasLeidas = 0;
        long lineasFiltradas = 0;
        long lineasConError = 0;
        long inicioNanos = System.nanoTime();

        try (BufferedReader lector = abrirLector(consulta.getArchivoEntrada());
             BufferedWriter escritor = abrirEscritor(consulta.getArchivoSalida());
             BufferedWriter log = abrirEscritor(consulta.getArchivoLogErrores())) {

            log.write("# Log de errores - Formato: [Linea N] Motivo | Contenido original");
            log.newLine();

            String lineaEncabezado = lector.readLine();
            if (lineaEncabezado == null || lineaEncabezado.trim().isEmpty()) {
                throw new CsvException("El archivo CSV esta vacio.");
            }

            String[] encabezado = parsearEncabezado(lineaEncabezado, separador);
            int numColumnas = encabezado.length;

            escritor.write(formatearSalida(encabezado, columnas, todas, separador));
            escritor.newLine();

            String linea;
            long numeroLinea = 1;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                lineasLeidas++;

                if (linea.trim().isEmpty()) {
                    registrarError(log, numeroLinea, "Linea vacia.", linea);
                    lineasConError++;
                    continue;
                }

                try {
                    String[] campos = parsearLinea(linea, separador, numColumnas);
                    if (filtro.cumple(campos)) {
                        if (todas) {
                            escritor.write(linea);
                        } else {
                            escritor.write(formatearSalida(campos, columnas, false, separador));
                        }
                        escritor.newLine();
                        lineasFiltradas++;
                    }
                } catch (CsvException.LineaInvalida e) {
                    registrarError(log, numeroLinea, e.getMessage(), linea);
                    lineasConError++;
                }

                if (lineasLeidas % INTERVALO_PROGRESO == 0) {
                    System.out.printf("  ... %,d lineas procesadas (%,d coincidencias, %,d errores)%n",
                            lineasLeidas, lineasFiltradas, lineasConError);
                }
            }
        }

        long duracionNanos = System.nanoTime() - inicioNanos;
        return new Resultado(lineasLeidas, lineasFiltradas, lineasConError, duracionNanos);
    }

    private BufferedReader abrirLector(File archivo) throws IOException {
        return new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), "UTF-8"),
                TAMANO_BUFFER
        );
    }

    private BufferedWriter abrirEscritor(File archivo) throws IOException {
        return new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), "UTF-8"),
                TAMANO_BUFFER
        );
    }

    private void asegurarDirectorio(File archivo) throws IOException {
        File padre = archivo.getAbsoluteFile().getParentFile();
        if (padre != null && !padre.exists() && !padre.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta: " + padre.getPath());
        }
    }

    private void validarArchivosDistintos(ConsultaCsv consulta) throws IOException, CsvException {
        File entrada = consulta.getArchivoEntrada().getCanonicalFile();
        File salida = consulta.getArchivoSalida().getCanonicalFile();
        File log = consulta.getArchivoLogErrores().getCanonicalFile();

        if (entrada.equals(salida)) {
            throw new CsvException("El archivo de salida no puede ser el mismo que el de entrada.");
        }
        if (entrada.equals(log)) {
            throw new CsvException("El archivo log no puede ser el mismo que el de entrada.");
        }
        if (salida.equals(log)) {
            throw new CsvException("El archivo de salida y el log deben tener rutas distintas.");
        }
    }

    private void registrarError(BufferedWriter log, long numLinea, String motivo, String linea)
            throws IOException {
        log.write("[Linea " + numLinea + "] " + motivo + " | " + linea);
        log.newLine();
    }

    private String[] parsearEncabezado(String linea, char separador) throws CsvException.LineaInvalida {
        String limpia = (!linea.isEmpty() && linea.charAt(0) == '\uFEFF') ? linea.substring(1) : linea;
        String[] cols = parsearConComillas(limpia, separador);
        for (int i = 0; i < cols.length; i++) {
            cols[i] = cols[i].trim();
        }
        return cols;
    }

    private String[] parsearLinea(String linea, char separador, int esperadas)
            throws CsvException.LineaInvalida {
        if (linea.indexOf('"') == -1) {
            return parsearSinComillas(linea, separador, esperadas);
        }
        String[] campos = parsearConComillas(linea, separador);
        if (campos.length != esperadas) {
            throw new CsvException.LineaInvalida(
                    "Se esperaban " + esperadas + " columnas y se encontraron " + campos.length + ".");
        }
        return campos;
    }

    private String[] parsearSinComillas(String linea, char separador, int esperadas)
            throws CsvException.LineaInvalida {
        String[] campos = new String[esperadas];
        int inicio = 0;
        int col = 0;

        for (int i = 0; i < linea.length(); i++) {
            if (linea.charAt(i) == separador) {
                if (col >= esperadas - 1) {
                    throw new CsvException.LineaInvalida(
                            "Numero excesivo de columnas (se esperaban " + esperadas + ").");
                }
                campos[col++] = linea.substring(inicio, i);
                inicio = i + 1;
            }
        }
        if (col != esperadas - 1) {
            throw new CsvException.LineaInvalida(
                    "Se esperaban " + esperadas + " columnas y se encontraron " + (col + 1) + ".");
        }
        campos[col] = linea.substring(inicio);
        return campos;
    }

    private String[] parsearConComillas(String linea, char separador)
            throws CsvException.LineaInvalida {
        String[] buffer = new String[16];
        int cantidad = 0;
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (enComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        actual.append('"');
                        i++;
                    } else {
                        enComillas = false;
                    }
                } else {
                    actual.append(c);
                }
            } else {
                if (c == '"' && actual.length() == 0) {
                    enComillas = true;
                } else if (c == separador) {
                    buffer = agregarCampo(buffer, cantidad++, actual.toString());
                    actual.setLength(0);
                } else {
                    actual.append(c);
                }
            }
        }
        if (enComillas) {
            throw new CsvException.LineaInvalida("Comillas dobles sin cerrar en la linea.");
        }
        buffer = agregarCampo(buffer, cantidad++, actual.toString());

        String[] resultado = new String[cantidad];
        System.arraycopy(buffer, 0, resultado, 0, cantidad);
        return resultado;
    }

    private String[] agregarCampo(String[] arreglo, int indice, String valor) {
        if (indice == arreglo.length) {
            String[] nuevo = new String[arreglo.length * 2];
            System.arraycopy(arreglo, 0, nuevo, 0, arreglo.length);
            arreglo = nuevo;
        }
        arreglo[indice] = valor;
        return arreglo;
    }

    private String formatearSalida(String[] campos, int[] indices, boolean todas, char separador) {
        StringBuilder sb = new StringBuilder();
        int total = todas ? campos.length : indices.length;
        for (int i = 0; i < total; i++) {
            if (i > 0) {
                sb.append(separador);
            }
            String valor = todas ? campos[i] : campos[indices[i]];
            escribirEscapado(sb, valor, separador);
        }
        return sb.toString();
    }

    private void escribirEscapado(StringBuilder sb, String campo, char separador) {
        if (campo.indexOf(separador) == -1 && campo.indexOf('"') == -1
                && campo.indexOf('\n') == -1 && campo.indexOf('\r') == -1) {
            sb.append(campo);
            return;
        }
        sb.append('"');
        for (int i = 0; i < campo.length(); i++) {
            char c = campo.charAt(i);
            if (c == '"') {
                sb.append("\"\"");
            } else {
                sb.append(c);
            }
        }
        sb.append('"');
    }

    public static class Resultado {
        private final long lineasLeidas;
        private final long lineasFiltradas;
        private final long lineasConError;
        private final long tiempoNanos;

        public Resultado(long lineasLeidas, long lineasFiltradas, long lineasConError, long tiempoNanos) {
            this.lineasLeidas = lineasLeidas;
            this.lineasFiltradas = lineasFiltradas;
            this.lineasConError = lineasConError;
            this.tiempoNanos = tiempoNanos;
        }

        public long getLineasLeidas() {
            return lineasLeidas;
        }

        public long getLineasFiltradas() {
            return lineasFiltradas;
        }

        public long getLineasConError() {
            return lineasConError;
        }

        // Tiepmo en milisegundos
        public double getTiempoMilis() {
            return tiempoNanos / 1_000_000.0;
        }

        // Tiempo en segundos
        public double getTiempoSegundos() {
            return tiempoNanos / 1_000_000_000.0;
        }

        // Rendimiento en lineas por segundo
        public double getLineasPorSegundo() {
            double seg = getTiempoSegundos();
            return seg > 0.0 ? lineasLeidas / seg : 0.0;
        }
    }
}
