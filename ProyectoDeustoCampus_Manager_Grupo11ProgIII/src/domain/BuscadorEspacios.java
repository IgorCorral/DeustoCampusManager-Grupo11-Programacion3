package domain;

import java.time.LocalDate;
import java.util.List;

// Algoritmos recursivos para buscar huecos libres.
// No usan la base de datos ni la interfaz: trabajan con las listas que reciben.
public class BuscadorEspacios {

	// RECURSIVIDAD LINEAL FINAL (como el máximo común divisor del tema 6A).
	// Devuelve el primer día libre empezando en "fecha" y mirando como mucho "diasQueQuedan" días.
	// Si en esos días no hay ninguno libre, devuelve null.
	public static LocalDate buscarPrimerDiaLibre(List<LocalDate> diasOcupados, LocalDate fecha, int diasQueQuedan) {
		//Caso base 1: ya no quedan días por mirar
		if (diasQueQuedan == 0) {
			return null;
		}

		//Caso base 2: ese día no está ocupado, así que es el primero libre
		if (!diasOcupados.contains(fecha)) {
			return fecha;
		}

		//Caso recursivo: se mira el día siguiente, con un día menos por mirar
		return buscarPrimerDiaLibre(diasOcupados, fecha.plusDays(1), diasQueQuedan - 1);
	}
}
