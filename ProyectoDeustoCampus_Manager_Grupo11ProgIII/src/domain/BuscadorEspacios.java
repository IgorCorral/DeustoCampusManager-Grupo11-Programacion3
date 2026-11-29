package domain;

import java.time.LocalDate;
import java.util.ArrayList;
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

	// BACK-TRACKING (recursividad múltiple, tema 6B).
	// Devuelve la combinación con MENOS espacios en la que caben al menos "personas".
	// Si hay empate, la que deja menos plazas vacías. Si no hay ninguna, devuelve una lista vacía.
	public static List<Espacio> buscarCombinacion(List<Espacio> espacios, int personas) {
		List<Espacio> mejor = new ArrayList<>();
		combinar(espacios, personas, 0, new ArrayList<>(), mejor);
		return mejor;
	}

	// Recorre el árbol de posibilidades: con el espacio de la posición "indice" hay dos caminos,
	// cogerlo o no cogerlo. "actual" es la combinación del camino que se está probando
	private static void combinar(List<Espacio> espacios, int personas, int indice, List<Espacio> actual,
			List<Espacio> mejor) {
		int plazas = sumarAforos(actual);

		//Caso base 1: en la combinación actual ya caben todos. Se guarda si es mejor que la que había
		if (plazas >= personas) {
			if (mejor.isEmpty() || actual.size() < mejor.size()
					|| (actual.size() == mejor.size() && plazas < sumarAforos(mejor))) {
				mejor.clear();
				mejor.addAll(actual);
			}
			return;
		}

		//Caso base 2: ya no quedan espacios por probar
		if (indice == espacios.size()) {
			return;
		}

		//Poda: si ya se usan tantos espacios como en la mejor combinación, por aquí no se puede mejorar
		if (!mejor.isEmpty() && actual.size() >= mejor.size()) {
			return;
		}

		//Camino 1: se coge el espacio
		actual.add(espacios.get(indice));
		combinar(espacios, personas, indice + 1, actual, mejor);
		//Vuelta atrás: se deshace la elección para probar el otro camino
		actual.remove(actual.size() - 1);

		//Camino 2: no se coge el espacio
		combinar(espacios, personas, indice + 1, actual, mejor);
	}

	// Suma el aforo de los espacios de una lista
	private static int sumarAforos(List<Espacio> espacios) {
		int total = 0;
		for (Espacio e : espacios) {
			total += e.getAforo();
		}
		return total;
	}
}
