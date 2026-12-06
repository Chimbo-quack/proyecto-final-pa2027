package analisis.datos;

import java.util.function.BiConsumer;

public class ModaFrecuencia implements BiConsumer<Double, Integer>{
	private Double moda;
	private Integer frecuenciaMaxima;

	public ModaFrecuencia() {
		this.frecuenciaMaxima = 0;
	}
	
	public Double getModa() {
		return this.moda;
	}
	
	@Override
	public void accept(Double k, Integer v) {
		// TODO Auto-generated method stub
		if(v > frecuenciaMaxima) {
			moda = k;
			frecuenciaMaxima = v;
		}
	}

}
