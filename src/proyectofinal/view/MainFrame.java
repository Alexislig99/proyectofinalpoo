package proyectofinal.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import proyectofinal.controller.AcademicoController;

public class MainFrame extends JFrame {
    private final AcademicoController controller;

    private JPanel mainContentPanel;
    private CardLayout cardLayout;

    private DashboardPanel dashboardPanel;
    private EstudiantesPanel estudiantesPanel;
    private DocentesPanel docentesPanel;
    private AsignaturasPanel asignaturasPanel;
    private MatriculasPanel matriculasPanel;
    private ReportesPanel reportesPanel;

    private JButton[] navButtons;
    private final String[] cardNames = {"DASHBOARD", "ESTUDIANTES", "DOCENTES", "ASIGNATURAS", "MATRICULAS", "REPORTES"};

    public MainFrame(AcademicoController controller) {
        this.controller = controller;
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistema de Gestión Académica - ESPE (MVC)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null); // Centrar en pantalla

        // Contenedor principal de la ventana
        JPanel rootPanel = new JPanel(new BorderLayout());
        setContentPane(rootPanel);

        // ==========================================
        // PANEL LATERAL (SIDEBAR)
        // ==========================================
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBackground(new Color(30, 31, 32));
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.DARK_GRAY));

        // Logo / Cabecera Sidebar
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(new EmptyBorder(25, 15, 25, 15));
        
        JLabel lblLogo = new JLabel("ESPE ACADÉMICO");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(new Color(52, 152, 219));
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        logoPanel.add(lblLogo, BorderLayout.CENTER);
        
        sidebarPanel.add(logoPanel);

        // Separador en la barra lateral
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Botones de Navegación
        String[] buttonLabels = {"Inicio", "Estudiantes", "Docentes", "Asignaturas", "Matrículas", "Reportes PDF"};
        navButtons = new JButton[buttonLabels.length];

        for (int i = 0; i < buttonLabels.length; i++) {
            final int index = i;
            navButtons[i] = new JButton(buttonLabels[i]);
            navButtons[i].setFont(new Font("Segoe UI", Font.BOLD, 13));
            navButtons[i].setMaximumSize(new Dimension(200, 40));
            navButtons[i].setPreferredSize(new Dimension(200, 40));
            navButtons[i].setAlignmentX(Component.CENTER_ALIGNMENT);
            navButtons[i].setFocusPainted(false);
            
            // Estilo por defecto FlatLaf flat button
            navButtons[i].putClientProperty("JButton.buttonType", "toolBarButton");
            navButtons[i].setHorizontalAlignment(SwingConstants.LEFT);
            navButtons[i].setBorder(new EmptyBorder(0, 20, 0, 0));

            navButtons[i].addActionListener(e -> switchCard(index));
            
            sidebarPanel.add(navButtons[i]);
            sidebarPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        // Información de sesión en el footer del sidebar
        sidebarPanel.add(Box.createVerticalGlue());
        
        JPanel userInfoPanel = new JPanel(new GridLayout(2, 1));
        userInfoPanel.setOpaque(false);
        userInfoPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel lblUser = new JLabel("Usuario: Administrador");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblUser.setForeground(Color.LIGHT_GRAY);
        userInfoPanel.add(lblUser);
        
        JLabel lblVersion = new JLabel("v1.0.0");
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblVersion.setForeground(Color.GRAY);
        userInfoPanel.add(lblVersion);
        
        sidebarPanel.add(userInfoPanel);
        rootPanel.add(sidebarPanel, BorderLayout.WEST);

        // ==========================================
        // PANEL PRINCIPAL (CARD LAYOUT)
        // ==========================================
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(new Color(40, 40, 40));

        // Inicializar subpaneles
        dashboardPanel = new DashboardPanel(controller);
        estudiantesPanel = new EstudiantesPanel(controller);
        docentesPanel = new DocentesPanel(controller);
        asignaturasPanel = new AsignaturasPanel(controller);
        matriculasPanel = new MatriculasPanel(controller);
        reportesPanel = new ReportesPanel(controller);

        // Agregar al card layout
        mainContentPanel.add(dashboardPanel, cardNames[0]);
        mainContentPanel.add(estudiantesPanel, cardNames[1]);
        mainContentPanel.add(docentesPanel, cardNames[2]);
        mainContentPanel.add(asignaturasPanel, cardNames[3]);
        mainContentPanel.add(matriculasPanel, cardNames[4]);
        mainContentPanel.add(reportesPanel, cardNames[5]);

        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        // Mostrar pestaña por defecto
        switchCard(0);
    }

    private void switchCard(int index) {
        // Cambiar pestaña activa
        cardLayout.show(mainContentPanel, cardNames[index]);

        // Resaltar botón activo y apagar los otros
        for (int i = 0; i < navButtons.length; i++) {
            if (i == index) {
                navButtons[i].setForeground(new Color(52, 152, 219));
                navButtons[i].setBackground(new Color(50, 50, 50));
            } else {
                navButtons[i].setForeground(Color.WHITE);
                navButtons[i].setBackground(null);
            }
        }

        // Refrescar dinámicamente los datos del panel seleccionado
        switch (index) {
            case 0:
                dashboardPanel.refreshStats();
                break;
            case 3:
                asignaturasPanel.refreshDocentes();
                break;
            case 4:
                matriculasPanel.refreshEstudiantes();
                lstAsignaturasRefresh();
                break;
            case 5:
                reportesPanel.refreshAsignaturas();
                reportesPanel.refreshDocentes();
                break;
        }
    }
    
    private void lstAsignaturasRefresh() {
        matriculasPanel.refreshAsignaturas();
    }
}
