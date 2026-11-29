package gui;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

import db.BDException;
import db.GestorDatos;
import domain.Espacio;

// Ventana del administrador para gestionar los espacios. Los datos se cambian editando las celdas de la tabla
public class VentanaEspacios extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final String[] TIPOS = { "Aula", "Laboratorio" };

	private GestorDatos gestor;
	private List<Espacio> espacios = new ArrayList<>(); // los espacios que se ven en la tabla
	private DefaultTableModel modelo = new DefaultTableModel(new String[] { "Código", "Tipo", "Nombre", "Aforo" }, 0) {
		private static final long serialVersionUID = 1L;

		// el código no se puede cambiar porque es la clave primaria
		@Override
		public boolean isCellEditable(int fila, int columna) {
			return columna != 0;
		}

		// con Integer la columna del aforo usa el editor de números de JTable:
		// si se escribe algo que no es un número, el borde se pone rojo y no deja terminar
		@Override
		public Class<?> getColumnClass(int columna) {
			return columna == 3 ? Integer.class : String.class;
		}
	};
	private JTable tabla = new JTable(modelo);

	public VentanaEspacios(JFrame padre, GestorDatos gestor) {
		super(padre, "Gestionar espacios", true);
		this.gestor = gestor;

		// EDITOR: el tipo se elige con un JComboBox dentro de la celda
		tabla.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(new JComboBox<>(TIPOS)));
		// cuando se termina de editar una celda se guarda el cambio en la base de datos
		modelo.addTableModelListener(e -> {
			if (e.getType() == TableModelEvent.UPDATE) {
				guardarFila(e.getFirstRow());
			}
		});

		JButton btnAnadir = new JButton("Añadir espacio");
		btnAnadir.addActionListener(e -> anadir());
		JButton btnEliminar = new JButton("Eliminar");
		btnEliminar.setEnabled(false); // solo se puede pulsar si hay un espacio seleccionado
		btnEliminar.addActionListener(e -> eliminar());
		tabla.getSelectionModel().addListSelectionListener(e -> btnEliminar.setEnabled(tabla.getSelectedRow() != -1));
		JPanel panelBotones = new JPanel();
		panelBotones.add(btnAnadir);
		panelBotones.add(btnEliminar);

		add(new JScrollPane(tabla), BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setSize(600, 400);
		setLocationRelativeTo(padre);
		cargarEspacios();
	}

	// lee los espacios de la base de datos y los pone en la tabla
	private void cargarEspacios() {
		try {
			espacios = gestor.getEspacios();
		} catch (BDException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
		}
		modelo.setRowCount(0);
		for (Espacio e : espacios) {
			modelo.addRow(new Object[] { e.getCodigo(), e.getTipo(), e.getNombre(), e.getAforo() });
		}
	}

	// guarda en la base de datos la fila que se acaba de editar
	private void guardarFila(int fila) {
		String codigo = (String) modelo.getValueAt(fila, 0);
		String tipo = (String) modelo.getValueAt(fila, 1);
		String nombre = ((String) modelo.getValueAt(fila, 2)).trim();
		Integer aforo = (Integer) modelo.getValueAt(fila, 3); // es null si se ha dejado vacío
		if (nombre.isEmpty() || aforo == null || aforo < 1) {
			JOptionPane.showMessageDialog(this, "El nombre no puede estar vacío y el aforo tiene que ser mayor que 0.");
		} else {
			try {
				gestor.actualizarEspacio(Espacio.crear(tipo, codigo, nombre, aforo));
			} catch (BDException ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
			}
		}
		// se vuelve a cargar la tabla con lo que hay en la base de datos cuando termine este evento
		SwingUtilities.invokeLater(() -> cargarEspacios());
	}

	// pide los datos del espacio nuevo con un JOptionPane que tiene varios campos (como en las prácticas)
	private void anadir() {
		JComboBox<String> comboTipo = new JComboBox<>(TIPOS);
		JTextField txtCodigo = new JTextField();
		JTextField txtNombre = new JTextField();
		JSpinner spinAforo = new JSpinner(new SpinnerNumberModel(30, 1, 500, 1)); // valor, mínimo, máximo, salto
		JComponent[] inputs = new JComponent[] { new JLabel("Tipo:"), comboTipo, new JLabel("Código:"), txtCodigo,
				new JLabel("Nombre:"), txtNombre, new JLabel("Aforo:"), spinAforo };
		int respuesta = JOptionPane.showConfirmDialog(this, inputs, "Nuevo espacio", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		if (respuesta != JOptionPane.OK_OPTION) {
			return;
		}
		String codigo = txtCodigo.getText().trim().toUpperCase();
		String nombre = txtNombre.getText().trim();
		if (codigo.isEmpty() || nombre.isEmpty()) {
			JOptionPane.showMessageDialog(this, "El código y el nombre no pueden estar vacíos.");
			return;
		}
		Espacio espacio = Espacio.crear((String) comboTipo.getSelectedItem(), codigo, nombre,
				(Integer) spinAforo.getValue());
		try {
			if (gestor.crearEspacio(espacio)) {
				cargarEspacios();
			} else {
				JOptionPane.showMessageDialog(this, "Ya hay un espacio con el código " + codigo + ".");
			}
		} catch (BDException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
		}
	}

	// pide confirmación y borra el espacio seleccionado (si no tiene reservas)
	private void eliminar() {
		Espacio espacio = espacios.get(tabla.getSelectedRow());
		int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar " + espacio + "?", "Eliminar espacio",
				JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			try {
				if (gestor.borrarEspacio(espacio)) {
					cargarEspacios();
				} else {
					JOptionPane.showMessageDialog(this, "No se puede eliminar un espacio que tiene reservas.");
				}
			} catch (BDException ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
			}
		}
	}
}
