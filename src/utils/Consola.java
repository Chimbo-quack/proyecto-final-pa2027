package utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

import particionamiento.ConsultaCsv;
import particionamiento.CsvException;
import particionamiento.Filtro;
import particionamiento.ProcesadorSecuencial;
import particionamiento.CsvException.ConsultaInvalida;
import particionamiento.ProcesadorSecuencial.Resultado;

public class Consola {

    private static final String ARCHIVO_SALIDA = "salida.csv";
    private static final String ARCHIVO_LOG = "errores.log";
    
    ArchivoManejador archivom;

    private final BufferedReader entrada;

    public Consola() {
        this.entrada = new BufferedReader(new InputStreamReader(System.in));
        this.archivom = new ArchivoManejador();
    }

    public String iniciar(ProcesadorSecuencial procesador, File archivoCsv) {
        System.out.println("PROCESADOR SECUENCIAL DE CSV");

        try {
            File csv = (archivoCsv != null) ? archivoCsv : detectarCsvPorDefecto();
            System.out.println("Archivo CSV: " + csv.getName());
            File salida = null;
            
            String[] encabezados = archivom.leerEncabezado(csv);
            mostrarColumnas(encabezados);

            boolean continuar = true;
            while (continuar) {
                int[] columnas = pedirColumnas(encabezados.length);
                boolean todas = (columnas == null);             //Pseudo SQL :v
                Filtro filtro = pedirFiltro(encabezados.length);
                salida = new File(ARCHIVO_SALIDA);
                File log = new File(ARCHIVO_LOG);
                ConsultaCsv consulta = new ConsultaCsv(csv, salida, log, columnas, todas, filtro);
              
                System.out.println("\nProcesando de forma secuencial");
                ProcesadorSecuencial.Resultado res = procesador.procesar(consulta);
                mostrarResultados(consulta, res);

                continuar = preguntarContinuar();
            }
            if(salida == null) {
            	return null;
            }
            return salida.getPath();
        } catch (IOException | CsvException e) {
            System.err.println("\nError: " + e.getMessage());
        }

        System.out.println("\nPrograma finalizado.");
        return null;
    }

    private File detectarCsvPorDefecto() throws CsvException {
        File directorioActual = new File(".");
        File[] archivos = directorioActual.listFiles();
        if (archivos == null) {
            throw new CsvException("No se pudo leer el directorio actual.");
        }

        File candidato = null;
        for (int i = 0; i < archivos.length; i++) {
            File f = archivos[i];
            if (!f.isFile() || !f.canRead()) {
                continue;
            }
            String nombre = f.getName();
            if (!nombre.toLowerCase().endsWith(".csv") || nombre.equalsIgnoreCase(ARCHIVO_SALIDA)) {
                continue;
            }
            if (candidato == null || f.length() > candidato.length()) {
                candidato = f;
            }
        }

        if (candidato == null) {
            throw new CsvException("No se encontro ningun archivo .csv en: "
                    + directorioActual.getAbsolutePath());
        }
        return candidato;
    }

    public void mostrarColumnas(String[] encabezados) {
        System.out.println("\nColumnas detectadas (" + encabezados.length + "):");
        for (int i = 0; i < encabezados.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, encabezados[i]);
        }
    }

    private int[] pedirColumnas(int totalColumnas) throws IOException {
        while (true) {
            System.out.print("\n>> Columnas de interes (ej. 1, 3, 5 o * para todas): ");
            String texto = leerLinea();
            if (texto.equals("*")) {
                return null;
            }
            if (texto.isEmpty()) {
                System.out.println("  -> Ingrese numeros separados por coma o '*'.");
                continue;
            }
            try {
                String[] partes = texto.split(",");
                int[] indices = new int[partes.length];
                for (int i = 0; i < partes.length; i++) {
                    int num = Integer.parseInt(partes[i].trim());
                    if (num < 1 || num > totalColumnas) {
                        throw new CsvException.ConsultaInvalida(
                                "Columna " + num + " fuera de rango (1 a " + totalColumnas + ").");
                    }
                    indices[i] = num - 1;
                }
                return indices;
            } catch (NumberFormatException e) {
                System.out.println("  -> Formato invalido. Ejemplo: 1, 3, 5");
            } catch (CsvException.ConsultaInvalida e) {
                System.out.println("  -> " + e.getMessage());
            }
        }
    }
    private Filtro pedirFiltro(int totalColumnas) throws IOException {
        while (true) {
            System.out.println("Numeros: =, !=, <, <=, >, >=  |  Texto: =, !=  |  Compuestos: AND");
            System.out.println("Ejemplos: col7 > 100  |  col7 >= 100 AND col7 <= 500  |  col2 = \"purchase\" AND col7 >= 100");
            System.out.print(">> Criterio de busqueda [Enter = sin filtro]: ");
            String texto = leerLinea();
            try {
                return Filtro.crear(texto, totalColumnas);
            } catch (CsvException.ConsultaInvalida e) {
                System.out.println("  -> " + e.getMessage());
            }
        }
    }

    private void mostrarResultados(ConsultaCsv consulta, ProcesadorSecuencial.Resultado res) {
        System.out.println("\nRESULTADOS");
        System.out.printf("  Criterio              : %s%n", consulta.getFiltro());
        System.out.printf("  Lineas leidas         : %,d%n", res.getLineasLeidas());
        System.out.printf("  Lineas filtradas      : %,d%n", res.getLineasFiltradas());
        System.out.printf("  Lineas con error      : %,d%n", res.getLineasConError());
        System.out.printf("  Tiempo total          : %.3f s (%.2f ms)%n",
                res.getTiempoSegundos(), res.getTiempoMilis());
        System.out.printf("  Rendimiento relativo  : %,.2f lineas/segundo%n", res.getLineasPorSegundo());
        System.out.println("  Archivo generado      : " + consulta.getArchivoSalida().getName());
        System.out.println("  Log de errores        : " + consulta.getArchivoLogErrores().getName());
    }

    private boolean preguntarContinuar() {
        System.out.print("\n¿Realizar otra consulta? (s/n): ");
        try {
            String resp = entrada.readLine();
            return resp != null && (resp.trim().equalsIgnoreCase("s") || resp.trim().equalsIgnoreCase("si"));
        } catch (IOException e) {
            return false;
        }
    }

    private String leerLinea() throws IOException {
        String linea = entrada.readLine();
        return linea != null ? linea.trim() : "";
    }
}
