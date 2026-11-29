package gui;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import db.BDException;
import db.GestorDatos;
import domain.EstadoReserva;
import domain.Reserva;
import domain.ReservaException;


public class VentanaAdmin extends JFrame {

	private static final long serialVersionUID = 1L;

	private GestorDatos gestor;
	private ReservaTableModel modelo;
	private JTable tabla;
	private JLabel lblContador = new JLabel();

	public VentanaAdmin(GestorDatos gestor) {
		this.gestor = gestor;
		modelo = new ReservaTableModel(new ArrayList<>());
		tabla = new JTable(modelo);
		cargarPendientes();

		JButton btnAprobar = new JButton("Aprobar");
		btnAprobar.addActionListener(e -> cambiarEstado(EstadoReserva.CONFIRMADA));
		JButton btnRechazar = new JButton("Rechazar");
		btnRechazar.addActionListener(e -> cambiarEstado(EstadoReserva.RECHAZADA));
		// los botones solo se pueden pulsar si hay una solicitud seleccionada
		btnAprobar.setEnabled(false);
		btnRechazar.setEnabled(false);
		tabla.getSelectionModel().addListSelectionListener(e -> {
			btnAprobar.setEnabled(tabla.getSelectedRow() != -1);
			btnRechazar.setEnabled(tabla.getSelectedRow() != -1);
		});
		JButton btnEspacios = new JButton("Gestionar espacios");
		btnEspacios.addActionListener(e -> new VentanaEspacios(this, gestor).setVisible(true));
		// al hacer dispose se cierra la ventana y se llama a windowClosed, que para el hilo
		JButton btnCerrarSesion = new JButton("Cerrar sesión");
		btnCerrarSesion.addActionListener(e -> {
			dispose();
			new VentanaLogin(gestor).setVisible(true);
		});
		JPanel panelBotones = new JPanel();
		panelBotones.add(btnAprobar);
		panelBotones.add(btnRechazar);
		panelBotones.add(btnEspacios);
		panelBotones.add(btnCerrarSesion);

		lblContador.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
		add(lblContador, BorderLayout.NORTH);
		add(new JScrollPane(tabla), BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		setTitle("Administración - Solicitudes de reserva pendientes");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(650, 300);
		setLocationRelativeTo(null);

		//HILO: cada pocos segundos se vuelven a leer las solicitudes pendientes, así el administrador
		//ve las nuevas sin hacer nada. La consulta se hace en este hilo y no en el de Swing,
		//por eso la ventana no se queda congelada mientras se lee la base de datos
		HiloRefresco hilo = new HiloRefresco(() -> {
			try {
				List<Reserva> pendientes = gestor.getReservasPendientes();
				//Los componentes de Swing solo se pueden cambiar desde el hilo de Swing: invokeLater
				SwingUtilities.invokeLater(() -> {
					//Si hay una fila seleccionada no se recarga, para no quitarle la selección
					if (tabla.getSelectedRow() == -1) {
						mostrarPendientes(pendientes);
					}
				});
			} catch (BDException ex) {
				System.err.println("No se han podido actualizar las solicitudes: " + ex.getMessage());
			}
		});
		hilo.start();
		//Al cerrar la ventana se para el hilo
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				hilo.interrupt();
			}
		});
	}

	// aprueba o rechaza la solicitud seleccionada y recarga la lista de pendientes
	private void cambiarEstado(EstadoReserva nuevoEstado) {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona una solicitud de la tabla.");
			return;
		}
		Reserva reserva = modelo.getReserva(fila);
		if (nuevoEstado == EstadoReserva.RECHAZADA) {
			int respuesta = JOptionPane.showConfirmDialog(this, "¿Rechazar la solicitud de "
					+ reserva.getUsuario().getNombre() + " para " + reserva.getEspacio() + "?", "Rechazar solicitud",
					JOptionPane.YES_NO_OPTION);
			if (respuesta != JOptionPane.YES_OPTION) {
				return;
			}
		}
		try {
			gestor.cambiarEstado(reserva, nuevoEstado);
		} catch (ReservaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		} catch (BDException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
		}
		cargarPendientes();
	}

	// recarga la tabla con las solicitudes pendientes que hay en la base de datos
	private void cargarPendientes() {
		try {
			mostrarPendientes(gestor.getReservasPendientes());
		} catch (BDException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
		}
	}

	// pone las solicitudes en la tabla y actualiza el contador de arriba
	private void mostrarPendientes(List<Reserva> pendientes) {
		modelo.setReservas(pendientes);
		lblContador.setText("Solicitudes pendientes: " + pendientes.size());
	}
}
