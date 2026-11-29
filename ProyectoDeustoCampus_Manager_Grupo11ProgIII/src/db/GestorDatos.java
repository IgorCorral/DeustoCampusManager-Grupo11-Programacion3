package db;

import java.time.LocalDate;
import java.util.List;

import domain.Espacio;
import domain.EstadoReserva;
import domain.Reserva;
import domain.ReservaException;
import domain.Usuario;

// Todos los métodos lanzan BDException si falla la base de datos
public interface GestorDatos {
	
	//Devuelve el usuario si el email y la contraseña son correctos, sino devuelve NULL
	Usuario login(String email, String contraseña) throws BDException;

	// da de alta un usuario normal; devuelve false si ya hay una cuenta con ese email
	boolean registrarUsuario(String email, String nombre, String contrasena) throws BDException;
	
	List<Espacio> buscarEspaciosLibres(LocalDate fecha, String hora) throws BDException;

	List<Espacio> getEspacios() throws BDException;

	// devuelve false si ya hay un espacio con ese código
	boolean crearEspacio(Espacio espacio) throws BDException;

	// cambia el nombre, el aforo y el tipo (el código no se puede cambiar)
	void actualizarEspacio(Espacio espacio) throws BDException;

	// devuelve false si no se puede borrar porque el espacio tiene reservas
	boolean borrarEspacio(Espacio espacio) throws BDException;

	// la reserva se crea PENDIENTE o CONFIRMADA según el tipo de espacio
	Reserva crearReserva(Usuario usuario, Espacio espacio, LocalDate fecha, String hora)
			throws ReservaException, BDException;

	List<Reserva> getReservas(Usuario usuario) throws BDException;

	List<Reserva> getReservasPendientes() throws BDException;

	// días en los que el espacio tiene una reserva activa a esa hora
	List<LocalDate> getDiasOcupados(Espacio espacio, String hora) throws BDException;

	// sirve para cancelar, aprobar o rechazar una reserva que sigue activa
	void cambiarEstado(Reserva reserva, EstadoReserva nuevoEstado) throws ReservaException, BDException;
}
