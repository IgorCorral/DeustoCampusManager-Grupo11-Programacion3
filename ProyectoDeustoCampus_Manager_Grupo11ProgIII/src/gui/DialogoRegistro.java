package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import db.BDException;
import db.GestorDatos;

// Ventana para crear una cuenta de usuario nueva
public class DialogoRegistro extends JDialog {

	private static final long serialVersionUID = 1L;

	private GestorDatos gestor;
	private JTextField txtEmail = new JTextField(20);
	private JTextField txtNombre = new JTextField(20);
	private JPasswordField txtContrasena = new JPasswordField(20);
	private JPasswordField txtRepetir = new JPasswordField(20);    
	private JButton btnCrear = new JButton("Crear cuenta");    
	private Border bordeNormal = txtEmail.getBorder(); // el borde que tienen los campos al principio

	public DialogoRegistro(JFrame padre, GestorDatos gestor) {
		super(padre, "Crear cuenta", true); // modal: hasta cerrarlo no se puede usar el login
		this.gestor = gestor;

		JPanel panelDatos = new JPanel(new GridLayout(4, 2, 5, 5));
		panelDatos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		panelDatos.add(new JLabel("Email:"));
		panelDatos.add(txtEmail);
		panelDatos.add(new JLabel("Nombre:"));
		panelDatos.add(txtNombre);
		panelDatos.add(new JLabel("Contraseña:"));
		panelDatos.add(txtContrasena);
		panelDatos.add(new JLabel("Repetir contraseña:"));        
		panelDatos.add(txtRepetir);
		
		//VALIDACIÓN VISUAL: cada vez que cambia el texto de un campo se vuelven a comprobar todos        
		DocumentListener listener = new DocumentListener() {            
			@Override            
			public void insertUpdate(DocumentEvent e) {                
				comprobarCampos();            
			}            
			@Override            
			public void removeUpdate(DocumentEvent e) {                
				comprobarCampos();           
			}           
			@Override            
			public void changedUpdate(DocumentEvent e) {                
				comprobarCampos();            
			}        
		};        
		txtEmail.getDocument().addDocumentListener(listener);        
		txtNombre.getDocument().addDocumentListener(listener);        
		txtContrasena.getDocument().addDocumentListener(listener);        
		txtRepetir.getDocument().addDocumentListener(listener);        
		JLabel lblAviso = new JLabel("El email tiene que ser de @opendeusto.es y la contraseña de 4 caracteres o más");        
		lblAviso.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));        
		btnCrear.setEnabled(false); // se activa cuando todos los campos están bien
		btnCrear.addActionListener(e -> crearCuenta());
		getRootPane().setDefaultButton(btnCrear);
		JPanel panelBoton = new JPanel();
		panelBoton.add(btnCrear);
		add(lblAviso, BorderLayout.NORTH);
		add(panelDatos, BorderLayout.CENTER);
		add(panelBoton, BorderLayout.SOUTH);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		pack();
		setLocationRelativeTo(padre);
	}

	// guarda el usuario nuevo en la base de datos si no hay otro con el mismo email
	private void crearCuenta() {
		String email = txtEmail.getText().trim();
		String nombre = txtNombre.getText().trim();
		String contrasena = new String(txtContrasena.getPassword());
		if (email.isEmpty() || nombre.isEmpty() || contrasena.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Rellena todos los campos.");
			return;
		}
		try {
			if (gestor.registrarUsuario(email, nombre, contrasena)) {
				JOptionPane.showMessageDialog(this, "Cuenta creada. Ya puedes entrar con tu email y tu contraseña.");
				dispose();
			} else {
				JOptionPane.showMessageDialog(this, "Ya hay una cuenta con ese email.");
			}
		} catch (BDException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
		}
	}
	// pone el borde de cada campo en verde si está bien o en rojo si está mal    
	// y solo activa el botón cuando están todos bien    
	private void comprobarCampos() {        
		String email = txtEmail.getText().trim();        
		String contrasena = new String(txtContrasena.getPassword());        
		boolean emailBien = email.endsWith("@opendeusto.es") && !email.startsWith("@");        
		boolean nombreBien = !txtNombre.getText().trim().isEmpty();       
		boolean contrasenaBien = contrasena.length() >= 4;        
		boolean repetirBien = contrasena.equals(new String(txtRepetir.getPassword()));        
		pintarBorde(txtEmail, emailBien);        
		pintarBorde(txtNombre, nombreBien);
		pintarBorde(txtContrasena, contrasenaBien); 
		pintarBorde(txtRepetir, repetirBien); 
		btnCrear.setEnabled(emailBien && nombreBien && contrasenaBien && repetirBien); } // si el campo está vacío se deja el borde normal, porque todavía no se ha escrito nada 
	private void pintarBorde(JTextField campo, boolean bien) { 
		if (campo.getDocument().getLength() == 0) { 
			campo.setBorder(bordeNormal); 
			} 
		else if (bien) {
			campo.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 0), 2)); 
			} 
		else { 
			campo.setBorder(BorderFactory.createLineBorder(Color.RED, 2)); 
			} 
		}
}
