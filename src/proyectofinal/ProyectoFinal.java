/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package proyectofinal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import proyectofinal.controller.AcademicoController;
import proyectofinal.view.MainFrame;

public class ProyectoFinal {

    public static void main(String[] args) {
        // Inicializar Look & Feel del sistema
        try {
            javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("No se pudo iniciar el Look & Feel del sistema");
        }

        // Ejecutar en el hilo de despacho de eventos
        SwingUtilities.invokeLater(() -> {
            AcademicoController controller = null;
            try {
                controller = new AcademicoController();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Error de Conexión a Base de Datos:\n" + e.getMessage() +
                        "\n\nLa aplicación se iniciará, pero las funciones que requieran guardar datos " +
                        "darán error hasta que el servicio de MongoDB local esté ejecutándose en localhost:27017.",
                        "Servidor MongoDB no detectado",
                        JOptionPane.WARNING_MESSAGE);
            }
            
            new MainFrame(controller).setVisible(true);
        });
    }
}
