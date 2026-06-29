package proyectofinal.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import proyectofinal.controller.AcademicoController;
import proyectofinal.exceptions.AcademicoException;
import proyectofinal.model.Asignatura;
import proyectofinal.model.Estudiante;
import proyectofinal.model.Matricula;

public class MatriculasPanel extends JPanel {
    private final AcademicoController controller;

    private JComboBox<Object> cbEstudiante;
    private JComboBox<String> cbPeriodo;
    private JList<Asignatura> lstAsignaturas;
    private DefaultListModel<Asignatura> listModelAsignaturas;
    private JTable tblMatriculas;
    private DefaultTableModel tableModel;

    private JButton btnMatricular;
    private JButton btnEliminar;
    private JButton btnPDF;

    public MatriculasPanel(AcademicoController controller) {
        this.controller = controller;
        initComponents();
        cargarDatos();
        refreshEstudiantes();
        refreshAsignaturas();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Título
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Matrícula de Estudiantes");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titlePanel.add(lblTitle, BorderLayout.WEST);

        JLabel lblSub = new JLabel("Matricule estudiantes en múltiples materias y genere su historial académico PDF.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        titlePanel.add(lblSub, BorderLayout.SOUTH);
        add(titlePanel, BorderLayout.NORTH);

        // ==========================================
        // FORMULARIO (Izquierda)
        // ==========================================
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.DARK_GRAY), "Proceso de Matrícula"),
                new EmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new Dimension(340, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Estudiante
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Seleccione Estudiante:"), gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        cbEstudiante = new JComboBox<>();
        formPanel.add(cbEstudiante, gbc);

        // Periodo
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Periodo Académico:"), gbc);
        gbc.gridx = 0; gbc.gridy = 3;
        cbPeriodo = new JComboBox<>(new String[]{"Abril - Agosto 2026", "Septiembre - Diciembre 2026"});
        formPanel.add(cbPeriodo, gbc);

        // Asignaturas (Lista de selección múltiple)
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Seleccione Materias (Use Ctrl para seleccionar varias):"), gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weighty = 0.5; // Espacio vertical en GridBag
        gbc.fill = GridBagConstraints.BOTH;
        listModelAsignaturas = new DefaultListModel<>();
        lstAsignaturas = new JList<>(listModelAsignaturas);
        lstAsignaturas.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane listScroller = new JScrollPane(lstAsignaturas);
        formPanel.add(listScroller, gbc);

        // Panel de botones
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        btnPanel.setOpaque(false);

        btnMatricular = new JButton("Registrar / Actualizar Matrícula");
        btnPDF = new JButton("Generar PDF Historial");
        btnPDF.setBackground(new Color(28, 54, 88));
        btnPDF.setForeground(Color.WHITE);
        btnEliminar = new JButton("Eliminar Matrícula");
        JButton btnLimpiar = new JButton("Limpiar Selección");

        btnPanel.add(btnMatricular);
        btnPanel.add(btnPDF);
        JPanel subBtn = new JPanel(new GridLayout(1, 2, 8, 8));
        subBtn.setOpaque(false);
        subBtn.add(btnEliminar);
        subBtn.add(btnLimpiar);
        btnPanel.add(subBtn);
        
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.WEST);

        // ==========================================
        // TABLA (Derecha/Centro)
        // ==========================================
        JPanel mainTablePanel = new JPanel(new BorderLayout(10, 10));
        mainTablePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.DARK_GRAY), "Matrículas Registradas"));

        String[] columnas = {"ID Matrícula", "Cédula", "Estudiante", "Periodo", "Fecha", "Cant. Materias"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblMatriculas = new JTable(tableModel);
        tblMatriculas.setRowHeight(25);
        tblMatriculas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Ocultar columna ID de la vista pero mantener en el modelo
        JScrollPane scrollPane = new JScrollPane(tblMatriculas);
        mainTablePanel.add(scrollPane, BorderLayout.CENTER);

        add(mainTablePanel, BorderLayout.CENTER);

        // ==========================================
        // EVENTOS
        // ==========================================
        btnMatricular.addActionListener(e -> registrarMatricula());
        btnEliminar.addActionListener(e -> eliminarMatricula());
        btnPDF.addActionListener(e -> generarPDFHistorial());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        tblMatriculas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblMatriculas.getSelectedRow();
                if (row >= 0) {
                    String estudianteCedula = tableModel.getValueAt(row, 1).toString();
                    String periodo = tableModel.getValueAt(row, 3).toString();
                    String matriculaId = tableModel.getValueAt(row, 0).toString();

                    seleccionarEstudianteEnCombo(estudianteCedula);
                    cbPeriodo.setSelectedItem(periodo);

                    // Seleccionar las materias en la JList
                    try {
                        Matricula mat = controller.listarMatriculas().stream()
                                .filter(m -> m.getId().equals(matriculaId))
                                .findFirst().orElse(null);
                        if (mat != null) {
                            seleccionarMateriasEnJList(mat.getAsignaturasCodigos());
                        }
                    } catch (Exception ex) {
                        // Silencioso
                    }
                }
            }
        });
    }

    private void registrarMatricula() {
        try {
            Object estObj = cbEstudiante.getSelectedItem();
            if (!(estObj instanceof Estudiante)) {
                throw new AcademicoException("Debe seleccionar un estudiante válido.");
            }
            Estudiante est = (Estudiante) estObj;
            String periodo = cbPeriodo.getSelectedItem().toString();

            List<Asignatura> selectedAsig = lstAsignaturas.getSelectedValuesList();
            if (selectedAsig.isEmpty()) {
                throw new AcademicoException("Debe seleccionar al menos una asignatura de la lista.");
            }

            List<String> codigos = new ArrayList<>();
            for (Asignatura asig : selectedAsig) {
                codigos.add(asig.getCodigo());
            }

            controller.matricularEstudiante(est.getCedula(), periodo, codigos);
            JOptionPane.showMessageDialog(this, "Matrícula registrada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatos();
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarMatricula() {
        int row = tblMatriculas.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una matrícula de la tabla para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar esta matrícula?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String id = tableModel.getValueAt(row, 0).toString();
                controller.eliminarMatricula(id);
                JOptionPane.showMessageDialog(this, "Matrícula eliminada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatos();
            } catch (AcademicoException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void generarPDFHistorial() {
        Object estObj = cbEstudiante.getSelectedItem();
        if (!(estObj instanceof Estudiante)) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un estudiante para generar el reporte.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Estudiante est = (Estudiante) estObj;
        String periodo = cbPeriodo.getSelectedItem().toString();

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Historial Académico PDF");
        fileChooser.setSelectedFile(new File("Historial_" + est.getCedula() + "_" + periodo.replace(" - ", "_") + ".pdf"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String path = fileToSave.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".pdf")) {
                path += ".pdf";
            }

            try {
                controller.generarReporteHistorial(path, est.getCedula(), periodo);
                JOptionPane.showMessageDialog(this, "Reporte PDF del Historial Académico generado con éxito.\nGuardado en: " + path, "PDF Generado", JOptionPane.INFORMATION_MESSAGE);
            } catch (AcademicoException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        if (cbEstudiante.getItemCount() > 0) cbEstudiante.setSelectedIndex(0);
        cbPeriodo.setSelectedIndex(0);
        lstAsignaturas.clearSelection();
        tblMatriculas.clearSelection();
    }

    private void cargarDatos() {
        tableModel.setRowCount(0);
        try {
            List<Matricula> lista = controller.listarMatriculas();
            for (Matricula mat : lista) {
                String nomEstudiante = "Desconocido";
                try {
                    Estudiante est = controller.buscarEstudiante(mat.getEstudianteCedula());
                    nomEstudiante = est.getApellido() + " " + est.getNombre();
                } catch (Exception e) {
                    // Silencioso
                }

                tableModel.addRow(new Object[]{
                        mat.getId(),
                        mat.getEstudianteCedula(),
                        nomEstudiante,
                        mat.getPeriodo(),
                        mat.getFecha(),
                        mat.getAsignaturasCodigos().size()
                });
            }
        } catch (AcademicoException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar matrículas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshEstudiantes() {
        cbEstudiante.removeAllItems();
        cbEstudiante.addItem("--- Seleccione Estudiante ---");
        try {
            List<Estudiante> estudiantes = controller.listarEstudiantes();
            for (Estudiante est : estudiantes) {
                cbEstudiante.addItem(est);
            }
        } catch (Exception e) {
            // Silencioso
        }
    }

    public void refreshAsignaturas() {
        listModelAsignaturas.clear();
        try {
            List<Asignatura> asignaturas = controller.listarAsignaturas();
            for (Asignatura asig : asignaturas) {
                listModelAsignaturas.addElement(asig);
            }
        } catch (Exception e) {
            // Silencioso
        }
    }

    private void seleccionarEstudianteEnCombo(String cedula) {
        for (int i = 0; i < cbEstudiante.getItemCount(); i++) {
            Object item = cbEstudiante.getItemAt(i);
            if (item instanceof Estudiante) {
                Estudiante est = (Estudiante) item;
                if (est.getCedula().equals(cedula)) {
                    cbEstudiante.setSelectedIndex(i);
                    return;
                }
            }
        }
        cbEstudiante.setSelectedIndex(0);
    }

    private void seleccionarMateriasEnJList(List<String> codigos) {
        lstAsignaturas.clearSelection();
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < listModelAsignaturas.size(); i++) {
            Asignatura asig = listModelAsignaturas.getElementAt(i);
            if (codigos.contains(asig.getCodigo())) {
                indices.add(i);
            }
        }
        // Convertir lista a array primitivo
        int[] arrIndices = new int[indices.size()];
        for (int i = 0; i < indices.size(); i++) {
            arrIndices[i] = indices.get(i);
        }
        lstAsignaturas.setSelectedIndices(arrIndices);
    }
}
