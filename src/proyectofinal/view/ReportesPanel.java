package proyectofinal.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.List;
import proyectofinal.controller.AcademicoController;
import proyectofinal.exceptions.AcademicoException;
import proyectofinal.model.Asignatura;
import proyectofinal.model.Docente;

public class ReportesPanel extends JPanel {
    private final AcademicoController controller;

    private JComboBox<Object> cbAsignatura;
    private JComboBox<Object> cbDocente;

    public ReportesPanel(AcademicoController controller) {
        this.controller = controller;
        initComponents();
        refreshAsignaturas();
        refreshDocentes();
    }

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(30, 30, 30, 30));

        // Cabecera
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Consultas y Reportes en PDF");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JLabel subtitleLabel = new JLabel("Genere reportes institucionales en formato PDF.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(Color.GRAY);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Grid de Reportes
        JPanel mainGrid = new JPanel(new GridLayout(1, 2, 20, 20));
        mainGrid.setOpaque(false);

        // Reporte 1: Estudiantes por Asignatura
        JPanel panelRep1 = new JPanel(new GridBagLayout());
        panelRep1.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.DARK_GRAY), "Reporte de Estudiantes por Asignatura"),
                new EmptyBorder(15, 15, 15, 15)
        ));
        panelRep1.setBackground(new Color(45, 48, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblAsigInfo = new JLabel("Seleccione una Asignatura:");
        lblAsigInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelRep1.add(lblAsigInfo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        cbAsignatura = new JComboBox<>();
        panelRep1.add(cbAsignatura, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        JButton btnGenRep1 = new JButton("Generar Reporte de Estudiantes (PDF)");
        btnGenRep1.setBackground(new Color(28, 54, 88));
        btnGenRep1.setForeground(Color.WHITE);
        btnGenRep1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelRep1.add(btnGenRep1, gbc);

        // Reporte 2: Asignaturas por Docente
        JPanel panelRep2 = new JPanel(new GridBagLayout());
        panelRep2.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.DARK_GRAY), "Reporte de Asignaturas por Docente"),
                new EmptyBorder(15, 15, 15, 15)
        ));
        panelRep2.setBackground(new Color(45, 48, 50));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weighty = 0;
        JLabel lblDocInfo = new JLabel("Seleccione un Docente:");
        lblDocInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelRep2.add(lblDocInfo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        cbDocente = new JComboBox<>();
        panelRep2.add(cbDocente, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        JButton btnGenRep2 = new JButton("Generar Reporte de Asignaturas (PDF)");
        btnGenRep2.setBackground(new Color(28, 54, 88));
        btnGenRep2.setForeground(Color.WHITE);
        btnGenRep2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelRep2.add(btnGenRep2, gbc);

        mainGrid.add(panelRep1);
        mainGrid.add(panelRep2);
        add(mainGrid, BorderLayout.CENTER);

        // ==========================================
        // EVENTOS
        // ==========================================
        btnGenRep1.addActionListener(e -> generarReporteEstudiantesPorAsignatura());
        btnGenRep2.addActionListener(e -> generarReporteAsignaturasPorDocente());
    }

    private void generarReporteEstudiantesPorAsignatura() {
        Object item = cbAsignatura.getSelectedItem();
        if (!(item instanceof Asignatura)) {
            JOptionPane.showMessageDialog(this, "Por favor seleccione una asignatura válida.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Asignatura asig = (Asignatura) item;

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte Estudiantes por Asignatura");
        fileChooser.setSelectedFile(new File("Estudiantes_" + asig.getCodigo() + ".pdf"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String path = fileToSave.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".pdf")) {
                path += ".pdf";
            }

            try {
                controller.generarReporteEstudiantesPorAsignatura(path, asig.getCodigo());
                JOptionPane.showMessageDialog(this, "Reporte PDF generado correctamente.\nGuardado en: " + path, "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } catch (AcademicoException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void generarReporteAsignaturasPorDocente() {
        Object item = cbDocente.getSelectedItem();
        if (!(item instanceof Docente)) {
            JOptionPane.showMessageDialog(this, "Por favor seleccione un docente válido.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Docente doc = (Docente) item;

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte Asignaturas por Docente");
        fileChooser.setSelectedFile(new File("Asignaturas_Docente_" + doc.getCedula() + ".pdf"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String path = fileToSave.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".pdf")) {
                path += ".pdf";
            }

            try {
                controller.generarReporteAsignaturasPorDocente(path, doc.getCedula());
                JOptionPane.showMessageDialog(this, "Reporte PDF generado correctamente.\nGuardado en: " + path, "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } catch (AcademicoException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshAsignaturas() {
        cbAsignatura.removeAllItems();
        cbAsignatura.addItem("--- Seleccione Asignatura ---");
        try {
            List<Asignatura> lista = controller.listarAsignaturas();
            for (Asignatura asig : lista) {
                cbAsignatura.addItem(asig);
            }
        } catch (Exception e) {
            // Silencioso
        }
    }

    public void refreshDocentes() {
        cbDocente.removeAllItems();
        cbDocente.addItem("--- Seleccione Docente ---");
        try {
            List<Docente> lista = controller.listarDocentes();
            for (Docente doc : lista) {
                cbDocente.addItem(doc);
            }
        } catch (Exception e) {
            // Silencioso
        }
    }
}
