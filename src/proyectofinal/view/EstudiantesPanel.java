package proyectofinal.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import proyectofinal.controller.AcademicoController;
import proyectofinal.exceptions.AcademicoException;
import proyectofinal.model.Estudiante;

public class EstudiantesPanel extends JPanel {
    private final AcademicoController controller;

    private JTextField txtCedula;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtEmail;
    private JTextField txtTelefono;
    private JTextField txtFechaNacimiento;
    private JTextField txtBuscar;
    private JTable tblEstudiantes;
    private DefaultTableModel tableModel;

    private JButton btnRegistrar;
    private JButton btnActualizar;
    private JButton btnEliminar;

    public EstudiantesPanel(AcademicoController controller) {
        this.controller = controller;
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Título del Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Gestión de Estudiantes");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titlePanel.add(lblTitle, BorderLayout.WEST);
        
        JLabel lblSub = new JLabel("Registre, modifique o elimine la información de los estudiantes.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        titlePanel.add(lblSub, BorderLayout.SOUTH);
        add(titlePanel, BorderLayout.NORTH);

        // ==========================================
        // FORMULARIO (Izquierda)
        // ==========================================
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.DARK_GRAY), "Datos del Estudiante"),
                new EmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new Dimension(320, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Cédula
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Cédula:"), gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        txtCedula = new JTextField();
        formPanel.add(txtCedula, gbc);

        // Nombre
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 0; gbc.gridy = 3;
        txtNombre = new JTextField();
        formPanel.add(txtNombre, gbc);

        // Apellido
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Apellido:"), gbc);
        gbc.gridx = 0; gbc.gridy = 5;
        txtApellido = new JTextField();
        formPanel.add(txtApellido, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Correo Electrónico:"), gbc);
        gbc.gridx = 0; gbc.gridy = 7;
        txtEmail = new JTextField();
        formPanel.add(txtEmail, gbc);

        // Teléfono
        gbc.gridx = 0; gbc.gridy = 8;
        formPanel.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 0; gbc.gridy = 9;
        txtTelefono = new JTextField();
        formPanel.add(txtTelefono, gbc);

        // Fecha de Nacimiento
        gbc.gridx = 0; gbc.gridy = 10;
        formPanel.add(new JLabel("Fecha de Nacimiento (AAAA-MM-DD):"), gbc);
        gbc.gridx = 0; gbc.gridy = 11;
        txtFechaNacimiento = new JTextField();
        formPanel.add(txtFechaNacimiento, gbc);

        // Panel de botones del formulario
        gbc.gridx = 0; gbc.gridy = 12;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);

        btnRegistrar = new JButton("Registrar");
        btnActualizar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        btnPanel.add(btnRegistrar);
        btnPanel.add(btnActualizar);
        btnPanel.add(btnEliminar);
        btnPanel.add(btnLimpiar);
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.WEST);

        // ==========================================
        // TABLA Y BÚSQUEDA (Derecha/Centro)
        // ==========================================
        JPanel mainTablePanel = new JPanel(new BorderLayout(10, 10));

        // Panel superior de búsqueda
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Buscar (Cédula o Nombre/Apellido):"), BorderLayout.WEST);
        txtBuscar = new JTextField();
        searchPanel.add(txtBuscar, BorderLayout.CENTER);
        
        JButton btnBuscar = new JButton("Buscar");
        searchPanel.add(btnBuscar, BorderLayout.EAST);
        mainTablePanel.add(searchPanel, BorderLayout.NORTH);

        // Tabla
        String[] columnas = {"Cédula", "Nombres", "Apellidos", "Email", "Teléfono", "Fecha Nac."};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblEstudiantes = new JTable(tableModel);
        tblEstudiantes.setRowHeight(25);
        tblEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tblEstudiantes);
        mainTablePanel.add(scrollPane, BorderLayout.CENTER);

        add(mainTablePanel, BorderLayout.CENTER);

        // ==========================================
        // EVENTOS
        // ==========================================
        btnRegistrar.addActionListener(e -> registrarEstudiante());
        btnActualizar.addActionListener(e -> actualizarEstudiante());
        btnEliminar.addActionListener(e -> eliminarEstudiante());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnBuscar.addActionListener(e -> buscarDatos());
        txtBuscar.addActionListener(e -> buscarDatos());

        tblEstudiantes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblEstudiantes.getSelectedRow();
                if (row >= 0) {
                    txtCedula.setText(tableModel.getValueAt(row, 0).toString());
                    txtNombre.setText(tableModel.getValueAt(row, 1).toString());
                    txtApellido.setText(tableModel.getValueAt(row, 2).toString());
                    txtEmail.setText(tableModel.getValueAt(row, 3).toString());
                    txtTelefono.setText(tableModel.getValueAt(row, 4).toString());
                    txtFechaNacimiento.setText(tableModel.getValueAt(row, 5).toString());
                    // Cédula no editable al modificar
                    txtCedula.setEditable(false);
                }
            }
        });
    }

    private void registrarEstudiante() {
        try {
            controller.registrarEstudiante(
                    txtCedula.getText(),
                    txtNombre.getText(),
                    txtApellido.getText(),
                    txtEmail.getText(),
                    txtTelefono.getText(),
                    txtFechaNacimiento.getText()
            );
            JOptionPane.showMessageDialog(this, "Estudiante registrado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatos();
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarEstudiante() {
        try {
            controller.actualizarEstudiante(
                    txtCedula.getText(),
                    txtNombre.getText(),
                    txtApellido.getText(),
                    txtEmail.getText(),
                    txtTelefono.getText(),
                    txtFechaNacimiento.getText()
            );
            JOptionPane.showMessageDialog(this, "Datos del estudiante actualizados.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatos();
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarEstudiante() {
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro que desea eliminar este estudiante?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.eliminarEstudiante(txtCedula.getText());
                JOptionPane.showMessageDialog(this, "Estudiante eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatos();
            } catch (AcademicoException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtCedula.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtEmail.setText("");
        txtTelefono.setText("");
        txtFechaNacimiento.setText("");
        txtCedula.setEditable(true);
        tblEstudiantes.clearSelection();
    }

    private void cargarDatos() {
        tableModel.setRowCount(0);
        try {
            List<Estudiante> lista = controller.listarEstudiantes();
            for (Estudiante est : lista) {
                tableModel.addRow(new Object[]{
                        est.getCedula(),
                        est.getNombre(),
                        est.getApellido(),
                        est.getEmail(),
                        est.getTelefono(),
                        est.getFechaNacimiento()
                });
            }
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar estudiantes de la base de datos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarDatos() {
        String query = txtBuscar.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            cargarDatos();
            return;
        }

        tableModel.setRowCount(0);
        try {
            List<Estudiante> lista = controller.listarEstudiantes();
            for (Estudiante est : lista) {
                if (est.getCedula().toLowerCase().contains(query) || 
                    est.getNombre().toLowerCase().contains(query) || 
                    est.getApellido().toLowerCase().contains(query)) {
                    
                    tableModel.addRow(new Object[]{
                            est.getCedula(),
                            est.getNombre(),
                            est.getApellido(),
                            est.getEmail(),
                            est.getTelefono(),
                            est.getFechaNacimiento()
                    });
                }
            }
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
