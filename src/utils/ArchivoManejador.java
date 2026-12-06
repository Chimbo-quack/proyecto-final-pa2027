package utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

import particionamiento.CsvException;

public class ArchivoManejador {
	int tamanyoBuffer;
	char separador = ',';
	
	public ArchivoManejador(int tamanyoBuffer) {
		this.tamanyoBuffer = tamanyoBuffer;
	}
	public ArchivoManejador(char separador) {
		this.separador = separador;
	}
	public ArchivoManejador(int tamanyoBuffer, char separador) {
		this.tamanyoBuffer = tamanyoBuffer;
		this.separador = separador;
	}
	
	public ArchivoManejador() {
	}
	
	public String[] leerEncabezado(File archivo) throws IOException, CsvException {
        try (BufferedReader lector = abrirLector(archivo)) {
            String primera = lector.readLine();
            if (primera == null || primera.trim().isEmpty()) {
                throw new CsvException("El archivo CSV esta vacio.");
            }
            return parsearEncabezado(primera, separador);
        }
    }
	
	private BufferedReader abrirLector(File archivo) throws IOException {
		if(tamanyoBuffer != 0) {
	        return new BufferedReader(
	                new InputStreamReader(new FileInputStream(archivo), "UTF-8"),
	                tamanyoBuffer
	        );
		}else {
			return new BufferedReader(
	                new InputStreamReader(new FileInputStream(archivo), "UTF-8")
	        );
		}
    }
	
	private String[] parsearEncabezado(String linea, char separador) throws CsvException.LineaInvalida {
        String limpia = (!linea.isEmpty() && linea.charAt(0) == '\uFEFF') ? linea.substring(1) : linea;
        String[] cols = parsearConComillas(limpia, separador);
        for (int i = 0; i < cols.length; i++) {
            cols[i] = cols[i].trim();
        }
        return cols;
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
}
