package analisis.datos;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.lang.Math;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import interfaz.AnalizadorDatos;
import utils.Cronometro;

public class AnalizadorDatosConcurrente extends AnalizadorDatos{

	private String fPath;
	private int nregistros;
	private double media;
	
	public AnalizadorDatosConcurrente(String fPath) {
		this.fPath = fPath;
	}
	
	public void ordenarArreglo(ArrayList<Double> arr) {
		arr.sort(new Comparator<Double>() {

			@Override
			public int compare(Double o1, Double o2) {
				// TODO Auto-generated method stub
				return o1.compareTo(o2);
			}
			
		});
		
	}
	
	public void calcularEstadisticas(int columna) {
		ArrayList<Double> columnaArr = leerColumna(columna);
		ordenarArreglo(columnaArr);
		
		this.media = media(columnaArr);
		System.out.println("Media: "+this.media);
		System.out.println("Mediana: "+mediana(columnaArr));
		System.out.println("Moda: "+moda(columnaArr));
		System.out.println("Rango: "+ rango(columnaArr));
		System.out.println("Q1: "+q1(columnaArr));
		System.out.println("Q3: "+q3(columnaArr));
		System.out.println("IQR: "+ iqr(columnaArr));
		System.out.println("Varianza: "+ varianza(columnaArr));
		System.out.println("Desviacion estandar: "+ devEst(columnaArr));
		System.out.println("Coeficiente de variacion: "+ coefVar(columnaArr));
	}
	
	
	
	private double media(List<Double> columna) {
		double sum = 0;
		Iterator<Double> it = columna.iterator();
		while (it.hasNext()) {
			sum += it.next();
		}
		return sum/columna.size();
	}
	
	private double mediana(List<Double> columna) {
		int mitad = (columna.size()/2);
		double mediana;
		if(columna.size() % 2 == 0) {
			//caso par: sumarlos y dividirlos entre 2
			mediana = ((columna.get(mitad - 1) + columna.get(mitad))/2);
		}else {
			mediana = columna.get(mitad);
		}
		return mediana;
	}
	
	private double moda(ArrayList<Double> columna) {
		HashMap<Double, Integer> frecuencias = new HashMap<Double, Integer>();
		Iterator<Double> it = columna.iterator();
		
		while (it.hasNext()) {
			Double valor = it.next();
			if(frecuencias.containsKey(valor)) {
				frecuencias.put(valor, frecuencias.get(valor)+1);
			}else {
				frecuencias.put(valor, 0);
			}
		}
		
		Double moda = columna.get(0);
		Integer maximaFrec = 0;
		ModaFrecuencia mf = new ModaFrecuencia();
		frecuencias.forEach(mf);
		
		return mf.getModa();
	}
	
	private double rango(ArrayList<Double> columna) {
		return columna.get(columna.size() - 1) - columna.get(0);
	}
	
	private double q1(ArrayList<Double> columna) {
		Double q1;
		// cuando es impar se debe descartar el elemento del centro, como es piso todos los casos son correctos
		q1 = mediana(columna.subList(0, columna.size()/2));
		return q1;
	}
	
	private double q3(ArrayList<Double> columna) {
		Double q3;
		if(columna.size() % 2 == 0) {
			//caso par: no afecta
			q3 = mediana(columna.subList(columna.size()/2, columna.size()));
		}else {
			//caso impar: saltar el centro
			q3 = mediana(columna.subList((columna.size()/2)+2, columna.size()));
		}
		return q3;
	}
	
	private double iqr(ArrayList<Double> columna) {
		return q3(columna) - q1(columna);
	}
	
	private double varianza (ArrayList<Double> columna) {
		double num = 0;
		Iterator<Double> it = columna.iterator();
		double media = media(columna);
		
		while (it.hasNext()) {
			Double valor = it.next();
			num += Math.pow(valor - media, 2);
		}
		return num/columna.size();
	}
	
	private double devEst(ArrayList<Double> columna) {
		return Math.sqrt(varianza(columna));
	}
	
	private double coefVar(ArrayList<Double> columna) {
		return (devEst(columna)/media(columna))*100;
	}
	
	private ArrayList<Double> leerColumna(int numeroCol) {
		ArrayList<Double> valores = new ArrayList<>();
		int count = 0;
		try (BufferedReader br = new BufferedReader(new FileReader(fPath))) {
            String linea;
            
            //Saltamos la primer linea
            br.readLine();
            System.out.println("Procesando de manera secuencial... ");
            while ((linea = br.readLine()) != null) {
            	count++;
            	// esto nada mas es para ver que hay progreso y no se esta ciclando, cada 1000 registros imprime cuantos se han leido
            	if(count % 100000 == 0) {
            		System.out.println("Se han leido "+ count +" registros");
            	}
            	String cols[] = linea.split(",");
            	try{
            		valores.add(Double.parseDouble(cols[numeroCol]));
            	}catch (NumberFormatException e) {
            		System.out.println("La columna ingresada no es valor numerico");
            		break;
            	}catch(ArrayIndexOutOfBoundsException e) {
            		System.out.println("La columna ingresada no existe");
            		break;
            	}
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }

        System.out.println("Registros leidos:" + count);
        this.nregistros = count;
		return valores;
	}
	
	
	
	public static void main(String args[]) {
		//AnalizadorDatos a = new AnalizadorDatos("/Users/gerardoev/Downloads/millon_registros.csv");
		//AnalizadorDatos a = new AnalizadorDatos("/Users/gerardoev/Downloads/64_millones_registros.csv");
		AnalizadorDatosConcurrente a = new AnalizadorDatosConcurrente("/Users/gerardoev/Downloads/archive/2019-Nov.csv");
		Instant inicio = Cronometro.iniciarCronometro();
		a.calcularEstadisticas(6);
		Cronometro.detenerCronometro(inicio);
	}
}
