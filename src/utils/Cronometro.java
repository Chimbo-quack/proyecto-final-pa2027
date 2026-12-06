package utils;

import java.time.Duration;
import java.time.Instant;

public class Cronometro {

	public static Instant iniciarCronometro() {
		return Instant.now();
	}
	
	public static void detenerCronometro(Instant inicio) {
		Instant fin = Instant.now();
		System.out.println("Tiempo de ejecucion:" + Duration.between(inicio, fin).toMillis() + " ms");
	}
}
