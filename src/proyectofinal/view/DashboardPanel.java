package proyectofinal.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import proyectofinal.controller.AcademicoController;

public class DashboardPanel extends JPanel {
    private final AcademicoController controller;
    private JLabel lblTotalEstudiantes;
    private JLabel lblTotalDocentes;
    private JLabel lblTotalAsignaturas;
    private JLabel lblTotalMatriculas;

    public DashboardPanel(AcademicoController controller) {
        this.controller = controller;
        initComponents();
        refreshStats();
    }

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(30, 30, 30, 30));

        // Cabecera del Dashboard
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Panel de Control Académico");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JLabel subtitleLabel = new JLabel("Resumen estadístico del periodo académico actual");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Grid de Tarjetas Estadísticas
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setOpaque(false);

        lblTotalEstudiantes = new JLabel("0");
        lblTotalDocentes = new JLabel("0");
        lblTotalAsignaturas = new JLabel("0");
        lblTotalMatriculas = new JLabel("0");

        cardsPanel.add(crearCardEstadistica("Estudiantes Registrados", lblTotalEstudiantes, new Color(41, 128, 185)));
        cardsPanel.add(crearCardEstadistica("Docentes Activos", lblTotalDocentes, new Color(39, 174, 96)));
        cardsPanel.add(crearCardEstadistica("Asignaturas Creadas", lblTotalAsignaturas, new Color(142, 68, 173)));
        cardsPanel.add(crearCardEstadistica("Matrículas Realizadas", lblTotalMatriculas, new Color(230, 126, 34)));

        add(cardsPanel, BorderLayout.CENTER);
        
        // Mensaje de Bienvenida en el footer
        JLabel footerLabel = new JLabel("Bienvenido al sistema. Use el panel lateral izquierdo para navegar.");
        footerLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        footerLabel.setForeground(Color.LIGHT_GRAY);
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(footerLabel, BorderLayout.SOUTH);
    }

    private JPanel crearCardEstadistica(String titulo, JLabel lblValor, Color colorAcento) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(60, 63, 65), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));
        // Aumentar un poco el brillo de fondo de las tarjetas en comparación con el fondo por defecto
        card.setBackground(new Color(45, 48, 50));

        // Panel para barra de acento de color
        JPanel accentBar = new JPanel();
        accentBar.setPreferredSize(new Dimension(5, 0));
        accentBar.setBackground(colorAcento);
        card.add(accentBar, BorderLayout.WEST);

        // Panel de textos
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        textPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(titulo);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(Color.LIGHT_GRAY);
        textPanel.add(lblTitle);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblValor.setForeground(Color.WHITE);
        textPanel.add(lblValor);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    public void refreshStats() {
        if (controller == null) return;
        
        // Ejecutar consultas estadísticas de forma asíncrona o directa manejando excepciones
        try {
            int estudiantes = controller.listarEstudiantes().size();
            int docentes = controller.listarDocentes().size();
            int asignaturas = controller.listarAsignaturas().size();
            int matriculas = controller.listarMatriculas().size();

            lblTotalEstudiantes.setText(String.valueOf(estudiantes));
            lblTotalDocentes.setText(String.valueOf(docentes));
            lblTotalAsignaturas.setText(String.valueOf(asignaturas));
            lblTotalMatriculas.setText(String.valueOf(matriculas));
        } catch (Exception e) {
            lblTotalEstudiantes.setText("N/D");
            lblTotalDocentes.setText("N/D");
            lblTotalAsignaturas.setText("N/D");
            lblTotalMatriculas.setText("N/D");
        }
    }
}
