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
import proyectofinal.model.Asignatura;
import proyectofinal.model.Docente;

public class AsignaturasPanel extends JPanel {
    private final AcademicoController controller;

    private JTextField txtCodigo;
    private JTextField txtNombre;
    private JTextField txtCreditos;
    private JComboBox<Object> cbDocente;
    private JTextField txtBuscar;
    private JTable tblAsignaturas;
    private DefaultTableModel tableModel;

    private JButton btnRegistrar;
    private JButton btnActualizar;
    private JButton btnEliminar;

    public AsignaturasPanel(AcademicoController controller) {
        this.controller = controller;
        initComponents();
        cargarDatos();
        refreshDocentes();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Título del Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Gestión de Asignaturas");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titlePanel.add(lblTitle, BorderLayout.WEST);
        
        JLabel lblSub = new JLabel("Registre, modifique o elimine asignaturas y asigne docentes.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        titlePanel.add(lblSub, BorderLayout.SOUTH);
        add(titlePanel, BorderLayout.NORTH);

        // ==========================================
        // FORMULARIO (Izquierda)
        // ==========================================
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.DARK_GRAY), "Datos de Asignatura"),
                new EmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new Dimension(320, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Código
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Código:"), gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        txtCodigo = new JTextField();
        formPanel.add(txtCodigo, gbc);

        // Nombre
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Nombre de Asignatura:"), gbc);
        gbc.gridx = 0; gbc.gridy = 3;
        txtNombre = new JTextField();
        formPanel.add(txtNombre, gbc);

        // Créditos
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Créditos:"), gbc);
        gbc.gridx = 0; gbc.gridy = 5;
        txtCreditos = new JTextField();
        formPanel.add(txtCreditos, gbc);

        // Docente
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Docente Responsable:"), gbc);
        gbc.gridx = 0; gbc.gridy = 7;
        cbDocente = new JComboBox<>();
        formPanel.add(cbDocente, gbc);

        // Panel de botones del formulario
        gbc.gridx = 0; gbc.gridy = 8;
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
        searchPanel.add(new JLabel("Buscar (Código o Nombre):"), BorderLayout.WEST);
        txtBuscar = new JTextField();
        searchPanel.add(txtBuscar, BorderLayout.CENTER);
        
        JButton btnBuscar = new JButton("Buscar");
        searchPanel.add(btnBuscar, BorderLayout.EAST);
        mainTablePanel.add(searchPanel, BorderLayout.NORTH);

        // Tabla
        String[] columnas = {"Código", "Asignatura", "Créditos", "Docente Cédula", "Docente Asignado"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblAsignaturas = new JTable(tableModel);
        tblAsignaturas.setRowHeight(25);
        tblAsignaturas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tblAsignaturas);
        mainTablePanel.add(scrollPane, BorderLayout.CENTER);

        add(mainTablePanel, BorderLayout.CENTER);

        // ==========================================
        // EVENTOS
        // ==========================================
        btnRegistrar.addActionListener(e -> registrarAsignatura());
        btnActualizar.addActionListener(e -> actualizarAsignatura());
        btnEliminar.addActionListener(e -> eliminarAsignatura());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnBuscar.addActionListener(e -> buscarDatos());
        txtBuscar.addActionListener(e -> buscarDatos());

        tblAsignaturas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblAsignaturas.getSelectedRow();
                if (row >= 0) {
                    txtCodigo.setText(tableModel.getValueAt(row, 0).toString());
                    txtNombre.setText(tableModel.getValueAt(row, 1).toString());
                    txtCreditos.setText(tableModel.getValueAt(row, 2).toString());
                    
                    String docCedula = tableModel.getValueAt(row, 3).toString();
                    seleccionarDocenteEnCombo(docCedula);
                    
                    txtCodigo.setEditable(false);
                }
            }
        });
    }

    private void registrarAsignatura() {
        try {
            String docenteCedula = getDocenteCedulaSeleccionado();
            controller.registrarAsignatura(
                    txtCodigo.getText(),
                    txtNombre.getText(),
                    txtCreditos.getText(),
                    docenteCedula
            );
            JOptionPane.showMessageDialog(this, "Asignatura registrada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatos();
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarAsignatura() {
        try {
            String docenteCedula = getDocenteCedulaSeleccionado();
            controller.actualizarAsignatura(
                    txtCodigo.getText(),
                    txtNombre.getText(),
                    txtCreditos.getText(),
                    docenteCedula
            );
            JOptionPane.showMessageDialog(this, "Datos de asignatura actualizados.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatos();
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarAsignatura() {
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro que desea eliminar esta asignatura?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.eliminarAsignatura(txtCodigo.getText());
                JOptionPane.showMessageDialog(this, "Asignatura eliminada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatos();
            } catch (AcademicoException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtCreditos.setText("");
        if (cbDocente.getItemCount() > 0) {
            cbDocente.setSelectedIndex(0);
        }
        txtCodigo.setEditable(true);
        tblAsignaturas.clearSelection();
    }

    private void cargarDatos() {
        tableModel.setRowCount(0);
        try {
            List<Asignatura> lista = controller.listarAsignaturas();
            for (Asignatura asig : lista) {
                String nomDocente = "Sin asignar";
                if (asig.getDocenteCedula() != null && !asig.getDocenteCedula().isEmpty()) {
                    try {
                        Docente doc = controller.buscarDocente(asig.getDocenteCedula());
                        nomDocente = doc.getApellido() + " " + doc.getNombre();
                    } catch (Exception e) {
                        nomDocente = "Error: Docente no encontrado (" + asig.getDocenteCedula() + ")";
                    }
                }
                tableModel.addRow(new Object[]{
                        asig.getCodigo(),
                        asig.getNombre(),
                        asig.getCreditos(),
                        asig.getDocenteCedula() != null ? asig.getDocenteCedula() : "",
                        nomDocente
                });
            }
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar asignaturas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
            List<Asignatura> lista = controller.listarAsignaturas();
            for (Asignatura asig : lista) {
                if (asig.getCodigo().toLowerCase().contains(query) || 
                    asig.getNombre().toLowerCase().contains(query)) {
                    
                    String nomDocente = "Sin asignar";
                    if (asig.getDocenteCedula() != null && !asig.getDocenteCedula().isEmpty()) {
                        try {
                            Docente doc = controller.buscarDocente(asig.getDocenteCedula());
                            nomDocente = doc.getApellido() + " " + doc.getNombre();
                        } catch (Exception e) {
                            nomDocente = "No encontrado";
                        }
                    }
                    tableModel.addRow(new Object[]{
                            asig.getCodigo(),
                            asig.getNombre(),
                            asig.getCreditos(),
                            asig.getDocenteCedula() != null ? asig.getDocenteCedula() : "",
                            nomDocente
                    });
                }
            }
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshDocentes() {
        cbDocente.removeAllItems();
        cbDocente.addItem("--- Sin Docente Asignado ---");
        try {
            List<Docente> docentes = controller.listarDocentes();
            for (Docente doc : docentes) {
                cbDocente.addItem(doc);
            }
        } catch (Exception e) {
            // Silencioso
        }
    }

    private String getDocenteCedulaSeleccionado() {
        Object item = cbDocente.getSelectedItem();
        if (item instanceof Docente) {
            return ((Docente) item).getCedula();
        }
        return "";
    }

    private void seleccionarDocenteEnCombo(String cedula) {
        if (cedula == null || cedula.isEmpty()) {
            cbDocente.setSelectedIndex(0);
            return;
        }
        
        for (int i = 0; i < cbDocente.getItemCount(); i++) {
            Object item = cbDocente.getItemAt(i);
            if (item instanceof Docente) {
                Docente doc = (Docente) item;
                if (doc.getCedula().equals(cedula)) {
                    cbDocente.setSelectedIndex(i);
                    return;
                }
            }
        }
        cbDocente.setSelectedIndex(0);
    }
}
