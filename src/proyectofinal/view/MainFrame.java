package proyectofinal.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import proyectofinal.controller.AcademicoController;
import proyectofinal.exceptions.AcademicoException;
import proyectofinal.model.Asignatura;
import proyectofinal.model.Docente;
import proyectofinal.model.Estudiante;
import proyectofinal.model.Matricula;

public class MainFrame extends javax.swing.JFrame {
    private final AcademicoController controller;

    // Modelos de tablas y listas
    private DefaultTableModel tableModelEst;
    private DefaultTableModel tableModelDoc;
    private DefaultTableModel tableModelAsig;
    private DefaultTableModel tableModelMat;
    private DefaultListModel<Asignatura> listModelAsignaturasMat;
    private List<Matricula> currentMatriculas = new ArrayList<>();

    public MainFrame(AcademicoController controller) {
        this.controller = controller;
        initComponents();
        customInit();
    }

    private void customInit() {
        // Enlazar los modelos de tabla creados programáticamente
        tableModelEst = (DefaultTableModel) tblEstudiantes.getModel();
        tableModelDoc = (DefaultTableModel) tblDocentes.getModel();
        tableModelAsig = (DefaultTableModel) tblAsignaturas.getModel();
        tableModelMat = (DefaultTableModel) tblMatriculas.getModel();

        // Inicializar JList
        listModelAsignaturasMat = new DefaultListModel<>();
        lstAsignaturasMat.setModel(listModelAsignaturasMat);

        // Inicializar combos estáticos
        cbPeriodoMat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Abril - Agosto 2026", "Septiembre - Diciembre 2026" }));

        // Cargar datos iniciales
        cargarEstudiantes();
        cargarDocentes();
        cargarAsignaturas();
        cargarMatriculas();
        refreshEstudiantesCombo();
        refreshAsignaturasList();
        refreshDocentesCombo();
        refreshAsignaturasComboRep();
        refreshDocentesComboRep();

        // Listener para cambio de pestañas para recargas dinámicas
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            switch (selectedIndex) {
                case 0:
                    cargarEstudiantes();
                    break;
                case 1:
                    cargarDocentes();
                    break;
                case 2:
                    cargarAsignaturas();
                    refreshDocentesCombo();
                    break;
                case 3:
                    cargarMatriculas();
                    refreshEstudiantesCombo();
                    refreshAsignaturasList();
                    break;
                case 4:
                    refreshAsignaturasComboRep();
                    refreshDocentesComboRep();
                    break;
            }
        });

        // --- Action Listeners for Estudiantes ---
        btnRegistrarEst.addActionListener(e -> registrarEstudiante());
        btnActualizarEst.addActionListener(e -> actualizarEstudiante());
        btnEliminarEst.addActionListener(e -> eliminarEstudiante());
        btnLimpiarEst.addActionListener(e -> limpiarFormularioEst());
        btnBuscarEst.addActionListener(e -> buscarEstudiantes());

        // --- Action Listeners for Docentes ---
        btnRegistrarDoc.addActionListener(e -> registrarDocente());
        btnActualizarDoc.addActionListener(e -> actualizarDocente());
        btnEliminarDoc.addActionListener(e -> eliminarDocente());
        btnLimpiarDoc.addActionListener(e -> limpiarFormularioDoc());
        btnBuscarDoc.addActionListener(e -> buscarDocentes());

        // --- Action Listeners for Asignaturas ---
        btnRegistrarAsig.addActionListener(e -> registrarAsignatura());
        btnActualizarAsig.addActionListener(e -> actualizarAsignatura());
        btnEliminarAsig.addActionListener(e -> eliminarAsignatura());
        btnLimpiarAsig.addActionListener(e -> limpiarFormularioAsig());
        btnBuscarAsig.addActionListener(e -> buscarAsignaturas());

        // --- Action Listeners for Matrículas ---
        btnMatricularMat.addActionListener(e -> registrarMatricula());
        btnPDFMat.addActionListener(e -> generarPDFHistorial());
        btnEliminarMat.addActionListener(e -> eliminarMatricula());
        btnLimpiarMat.addActionListener(e -> limpiarFormularioMat());

        // --- Action Listeners for Reportes ---
        btnGenRep1.addActionListener(e -> generarReporteEstudiantesPorAsignatura());
        btnGenRep2.addActionListener(e -> generarReporteAsignaturasPorDocente());

        // --- Table Selection Listeners ---
        tblEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblEstudiantes.getSelectedRow();
                if (selectedRow >= 0) {
                    txtCedulaEst.setText(tableModelEst.getValueAt(selectedRow, 0).toString());
                    txtNombreEst.setText(tableModelEst.getValueAt(selectedRow, 1).toString());
                    txtApellidoEst.setText(tableModelEst.getValueAt(selectedRow, 2).toString());
                    txtEmailEst.setText(tableModelEst.getValueAt(selectedRow, 3).toString());
                    txtTelefonoEst.setText(tableModelEst.getValueAt(selectedRow, 4).toString());
                    txtFechaNacimientoEst.setText(tableModelEst.getValueAt(selectedRow, 5).toString());
                    txtCedulaEst.setEditable(false);
                }
            }
        });

        tblDocentes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblDocentes.getSelectedRow();
                if (selectedRow >= 0) {
                    txtCedulaDoc.setText(tableModelDoc.getValueAt(selectedRow, 0).toString());
                    txtNombreDoc.setText(tableModelDoc.getValueAt(selectedRow, 1).toString());
                    txtApellidoDoc.setText(tableModelDoc.getValueAt(selectedRow, 2).toString());
                    txtEmailDoc.setText(tableModelDoc.getValueAt(selectedRow, 3).toString());
                    txtTelefonoDoc.setText(tableModelDoc.getValueAt(selectedRow, 4).toString());
                    txtEspecialidadDoc.setText(tableModelDoc.getValueAt(selectedRow, 5).toString());
                    txtCedulaDoc.setEditable(false);
                }
            }
        });

        tblAsignaturas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblAsignaturas.getSelectedRow();
                if (selectedRow >= 0) {
                    txtCodigoAsig.setText(tableModelAsig.getValueAt(selectedRow, 0).toString());
                    txtNombreAsig.setText(tableModelAsig.getValueAt(selectedRow, 1).toString());
                    txtCreditosAsig.setText(tableModelAsig.getValueAt(selectedRow, 2).toString());
                    String docenteCedula = tableModelAsig.getValueAt(selectedRow, 3) != null ? tableModelAsig.getValueAt(selectedRow, 3).toString() : "";
                    seleccionarDocenteEnComboAsig(docenteCedula);
                    txtCodigoAsig.setEditable(false);
                }
            }
        });

        tblMatriculas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblMatriculas.getSelectedRow();
                if (selectedRow >= 0) {
                    String cedula = tableModelMat.getValueAt(selectedRow, 1).toString();
                    String periodo = tableModelMat.getValueAt(selectedRow, 3).toString();
                    seleccionarEstudianteEnComboMat(cedula);
                    cbPeriodoMat.setSelectedItem(periodo);
                    String idMatricula = tableModelMat.getValueAt(selectedRow, 0).toString();
                    for (Matricula m : currentMatriculas) {
                        if (m.getId().equals(idMatricula)) {
                            seleccionarMateriasEnJListMat(m.getAsignaturasCodigos());
                            break;
                        }
                    }
                }
            }
        });
    }

    // ==========================================
    // MÓDULO ESTUDIANTES
    // ==========================================
    private void registrarEstudiante() {
        executeInBackground(() -> {
            controller.registrarEstudiante(
                    txtCedulaEst.getText(),
                    txtNombreEst.getText(),
                    txtApellidoEst.getText(),
                    txtEmailEst.getText(),
                    txtTelefonoEst.getText(),
                    txtFechaNacimientoEst.getText()
            );
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Estudiante registrado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormularioEst();
                cargarEstudiantes();
            });
        }, "Error al registrar estudiante");
    }

    private void actualizarEstudiante() {
        executeInBackground(() -> {
            controller.actualizarEstudiante(
                    txtCedulaEst.getText(),
                    txtNombreEst.getText(),
                    txtApellidoEst.getText(),
                    txtEmailEst.getText(),
                    txtTelefonoEst.getText(),
                    txtFechaNacimientoEst.getText()
            );
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Datos del estudiante actualizados.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormularioEst();
                cargarEstudiantes();
            });
        }, "Error al actualizar estudiante");
    }

    private void eliminarEstudiante() {
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro que desea eliminar este estudiante?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            executeInBackground(() -> {
                controller.eliminarEstudiante(txtCedulaEst.getText());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Estudiante eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormularioEst();
                    cargarEstudiantes();
                });
            }, "Error al eliminar estudiante");
        }
    }

    private void limpiarFormularioEst() {
        txtCedulaEst.setText("");
        txtNombreEst.setText("");
        txtApellidoEst.setText("");
        txtEmailEst.setText("");
        txtTelefonoEst.setText("");
        txtFechaNacimientoEst.setText("");
        txtCedulaEst.setEditable(true);
        tblEstudiantes.clearSelection();
    }

    private void cargarEstudiantes() {
        if (tableModelEst == null) return;
        tableModelEst.setRowCount(0);
        executeInBackground(() -> {
            List<Estudiante> lista = controller.listarEstudiantes();
            SwingUtilities.invokeLater(() -> {
                for (Estudiante est : lista) {
                    tableModelEst.addRow(new Object[]{
                            est.getCedula(),
                            est.getNombre(),
                            est.getApellido(),
                            est.getEmail(),
                            est.getTelefono(),
                            est.getFechaNacimiento()
                    });
                }
            });
        }, "Error al cargar estudiantes");
    }

    private void buscarEstudiantes() {
        if (tableModelEst == null) return;
        String query = txtBuscarEst.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            cargarEstudiantes();
            return;
        }

        tableModelEst.setRowCount(0);
        executeInBackground(() -> {
            List<Estudiante> lista = controller.listarEstudiantes();
            SwingUtilities.invokeLater(() -> {
                for (Estudiante est : lista) {
                    if (est.getCedula().toLowerCase().contains(query) || 
                        est.getNombre().toLowerCase().contains(query) || 
                        est.getApellido().toLowerCase().contains(query)) {
                        
                        tableModelEst.addRow(new Object[]{
                                est.getCedula(),
                                est.getNombre(),
                                est.getApellido(),
                                est.getEmail(),
                                est.getTelefono(),
                                est.getFechaNacimiento()
                        });
                    }
                }
            });
        }, "Error al buscar estudiantes");
    }

    // ==========================================
    // MÓDULO DOCENTES
    // ==========================================
    private void registrarDocente() {
        executeInBackground(() -> {
            controller.registrarDocente(
                    txtCedulaDoc.getText(),
                    txtNombreDoc.getText(),
                    txtApellidoDoc.getText(),
                    txtEmailDoc.getText(),
                    txtTelefonoDoc.getText(),
                    txtEspecialidadDoc.getText()
            );
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Docente registrado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormularioDoc();
                cargarDocentes();
            });
        }, "Error al registrar docente");
    }

    private void actualizarDocente() {
        executeInBackground(() -> {
            controller.actualizarDocente(
                    txtCedulaDoc.getText(),
                    txtNombreDoc.getText(),
                    txtApellidoDoc.getText(),
                    txtEmailDoc.getText(),
                    txtTelefonoDoc.getText(),
                    txtEspecialidadDoc.getText()
            );
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Datos del docente actualizados.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormularioDoc();
                cargarDocentes();
            });
        }, "Error al actualizar docente");
    }

    private void eliminarDocente() {
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro que desea eliminar este docente?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            executeInBackground(() -> {
                controller.eliminarDocente(txtCedulaDoc.getText());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Docente eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormularioDoc();
                    cargarDocentes();
                });
            }, "Error al eliminar docente");
        }
    }

    private void limpiarFormularioDoc() {
        txtCedulaDoc.setText("");
        txtNombreDoc.setText("");
        txtApellidoDoc.setText("");
        txtEmailDoc.setText("");
        txtTelefonoDoc.setText("");
        txtEspecialidadDoc.setText("");
        txtCedulaDoc.setEditable(true);
        tblDocentes.clearSelection();
    }

    private void cargarDocentes() {
        if (tableModelDoc == null) return;
        tableModelDoc.setRowCount(0);
        executeInBackground(() -> {
            List<Docente> lista = controller.listarDocentes();
            SwingUtilities.invokeLater(() -> {
                for (Docente doc : lista) {
                    tableModelDoc.addRow(new Object[]{
                            doc.getCedula(),
                            doc.getNombre(),
                            doc.getApellido(),
                            doc.getEmail(),
                            doc.getTelefono(),
                            doc.getEspecialidad()
                    });
                }
            });
        }, "Error al cargar docentes");
    }

    private void buscarDocentes() {
        if (tableModelDoc == null) return;
        String query = txtBuscarDoc.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            cargarDocentes();
            return;
        }

        tableModelDoc.setRowCount(0);
        executeInBackground(() -> {
            List<Docente> lista = controller.listarDocentes();
            SwingUtilities.invokeLater(() -> {
                for (Docente doc : lista) {
                    if (doc.getCedula().toLowerCase().contains(query) || 
                        doc.getNombre().toLowerCase().contains(query) || 
                        doc.getApellido().toLowerCase().contains(query)) {
                        
                        tableModelDoc.addRow(new Object[]{
                                doc.getCedula(),
                                doc.getNombre(),
                                doc.getApellido(),
                                doc.getEmail(),
                                doc.getTelefono(),
                                doc.getEspecialidad()
                        });
                    }
                }
            });
        }, "Error al buscar docentes");
    }

    // ==========================================
    // MÓDULO ASIGNATURAS
    // ==========================================
    private void registrarAsignatura() {
        executeInBackground(() -> {
            String docenteCedula = "";
            Object selectedDoc = cbDocenteAsig.getSelectedItem();
            if (selectedDoc instanceof Docente) {
                docenteCedula = ((Docente) selectedDoc).getCedula();
            }

            controller.registrarAsignatura(
                    txtCodigoAsig.getText(),
                    txtNombreAsig.getText(),
                    txtCreditosAsig.getText(),
                    docenteCedula
            );
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Asignatura registrada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormularioAsig();
                cargarAsignaturas();
            });
        }, "Error al registrar asignatura");
    }

    private void actualizarAsignatura() {
        executeInBackground(() -> {
            String docenteCedula = "";
            Object selectedDoc = cbDocenteAsig.getSelectedItem();
            if (selectedDoc instanceof Docente) {
                docenteCedula = ((Docente) selectedDoc).getCedula();
            }

            controller.actualizarAsignatura(
                    txtCodigoAsig.getText(),
                    txtNombreAsig.getText(),
                    txtCreditosAsig.getText(),
                    docenteCedula
            );
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Asignatura modificada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormularioAsig();
                cargarAsignaturas();
            });
        }, "Error al actualizar asignatura");
    }

    private void eliminarAsignatura() {
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro que desea eliminar esta asignatura?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            executeInBackground(() -> {
                controller.eliminarAsignatura(txtCodigoAsig.getText());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Asignatura eliminada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormularioAsig();
                    cargarAsignaturas();
                });
            }, "Error al eliminar asignatura");
        }
    }

    private void limpiarFormularioAsig() {
        txtCodigoAsig.setText("");
        txtNombreAsig.setText("");
        txtCreditosAsig.setText("");
        if (cbDocenteAsig.getItemCount() > 0) {
            cbDocenteAsig.setSelectedIndex(0);
        }
        txtCodigoAsig.setEditable(true);
        tblAsignaturas.clearSelection();
    }

    private void cargarAsignaturas() {
        if (tableModelAsig == null) return;
        tableModelAsig.setRowCount(0);
        executeInBackground(() -> {
            List<Asignatura> lista = controller.listarAsignaturas();
            List<Docente> docentes = controller.listarDocentes();
            java.util.Map<String, String> docenteMap = new java.util.HashMap<>();
            for (Docente doc : docentes) {
                docenteMap.put(doc.getCedula(), doc.getApellido() + " " + doc.getNombre());
            }
            SwingUtilities.invokeLater(() -> {
                for (Asignatura asig : lista) {
                    String nomDocente = "Sin asignar";
                    if (asig.getDocenteCedula() != null && !asig.getDocenteCedula().isEmpty()) {
                        nomDocente = docenteMap.getOrDefault(asig.getDocenteCedula(), "Sin asignar");
                    }
                    tableModelAsig.addRow(new Object[]{
                            asig.getCodigo(),
                            asig.getNombre(),
                            asig.getCreditos(),
                            asig.getDocenteCedula(),
                            nomDocente
                    });
                }
            });
        }, "Error al cargar asignaturas");
    }

    private void buscarAsignaturas() {
        if (tableModelAsig == null) return;
        String query = txtBuscarAsig.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            cargarAsignaturas();
            return;
        }

        tableModelAsig.setRowCount(0);
        executeInBackground(() -> {
            List<Asignatura> lista = controller.listarAsignaturas();
            List<Docente> docentes = controller.listarDocentes();
            java.util.Map<String, String> docenteMap = new java.util.HashMap<>();
            for (Docente doc : docentes) {
                docenteMap.put(doc.getCedula(), doc.getApellido() + " " + doc.getNombre());
            }
            SwingUtilities.invokeLater(() -> {
                for (Asignatura asig : lista) {
                    if (asig.getCodigo().toLowerCase().contains(query) || 
                        asig.getNombre().toLowerCase().contains(query)) {
                        
                        String nomDocente = "Sin asignar";
                        if (asig.getDocenteCedula() != null && !asig.getDocenteCedula().isEmpty()) {
                            nomDocente = docenteMap.getOrDefault(asig.getDocenteCedula(), "Sin asignar");
                        }
                        tableModelAsig.addRow(new Object[]{
                                asig.getCodigo(),
                                asig.getNombre(),
                                asig.getCreditos(),
                                asig.getDocenteCedula(),
                                nomDocente
                        });
                    }
                }
            });
        }, "Error al buscar asignaturas");
    }

    private void refreshDocentesCombo() {
        if (cbDocenteAsig == null) return;
        cbDocenteAsig.removeAllItems();
        cbDocenteAsig.addItem("--- Sin Docente ---");
        executeInBackground(() -> {
            List<Docente> docentes = controller.listarDocentes();
            SwingUtilities.invokeLater(() -> {
                for (Docente doc : docentes) {
                    cbDocenteAsig.addItem(doc);
                }
            });
        }, "Error al actualizar combo de docentes");
    }

    private void seleccionarDocenteEnComboAsig(String cedula) {
        if (cbDocenteAsig == null) return;
        if (cedula == null || cedula.isEmpty()) {
            cbDocenteAsig.setSelectedIndex(0);
            return;
        }
        for (int i = 0; i < cbDocenteAsig.getItemCount(); i++) {
            Object obj = cbDocenteAsig.getItemAt(i);
            if (obj instanceof Docente) {
                Docente doc = (Docente) obj;
                if (doc.getCedula().equals(cedula)) {
                    cbDocenteAsig.setSelectedIndex(i);
                    return;
                }
            }
        }
        cbDocenteAsig.setSelectedIndex(0);
    }

    // ==========================================
    // MÓDULO MATRÍCULAS
    // ==========================================
    private void registrarMatricula() {
        try {
            Object estObj = cbEstudianteMat.getSelectedItem();
            if (!(estObj instanceof Estudiante)) {
                throw new AcademicoException("Debe seleccionar un estudiante válido.");
            }
            Estudiante est = (Estudiante) estObj;
            String periodo = cbPeriodoMat.getSelectedItem().toString();

            List<Asignatura> selectedAsig = lstAsignaturasMat.getSelectedValuesList();
            if (selectedAsig.isEmpty()) {
                throw new AcademicoException("Debe seleccionar al menos una asignatura de la lista.");
            }

            List<String> codigos = new ArrayList<>();
            for (Asignatura asig : selectedAsig) {
                codigos.add(asig.getCodigo());
            }

            executeInBackground(() -> {
                controller.matricularEstudiante(est.getCedula(), periodo, codigos);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Matrícula registrada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormularioMat();
                    cargarMatriculas();
                });
            }, "Error al registrar matrícula");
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
            String id = tableModelMat.getValueAt(row, 0).toString();
            executeInBackground(() -> {
                controller.eliminarMatricula(id);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Matrícula eliminada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormularioMat();
                    cargarMatriculas();
                });
            }, "Error al eliminar matrícula");
        }
    }

    private void generarPDFHistorial() {
        int row = tblMatriculas.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una matrícula de la tabla para generar su historial PDF.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String cedula = tableModelMat.getValueAt(row, 1).toString();
        String periodo = tableModelMat.getValueAt(row, 3).toString();

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Historial Académico PDF");
        fileChooser.setSelectedFile(new File("Historial_" + cedula + "_" + periodo.replace(" ", "_") + ".pdf"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String path = fileToSave.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".pdf")) {
                path += ".pdf";
            }
            final String finalPath = path;

            executeInBackground(() -> {
                controller.generarReporteHistorial(finalPath, cedula, periodo);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Historial académico PDF generado correctamente.\nGuardado en: " + finalPath, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                });
            }, "Error al generar historial PDF");
        }
    }

    private void limpiarFormularioMat() {
        if (cbEstudianteMat.getItemCount() > 0) cbEstudianteMat.setSelectedIndex(0);
        cbPeriodoMat.setSelectedIndex(0);
        lstAsignaturasMat.clearSelection();
        tblMatriculas.clearSelection();
    }

    private void cargarMatriculas() {
        if (tableModelMat == null) return;
        tableModelMat.setRowCount(0);
        executeInBackground(() -> {
            List<Matricula> lista = controller.listarMatriculas();
            this.currentMatriculas = lista; // Cache list in memory
            List<Estudiante> estudiantes = controller.listarEstudiantes();
            java.util.Map<String, String> estudianteMap = new java.util.HashMap<>();
            for (Estudiante est : estudiantes) {
                estudianteMap.put(est.getCedula(), est.getApellido() + " " + est.getNombre());
            }
            SwingUtilities.invokeLater(() -> {
                for (Matricula mat : lista) {
                    String nomEstudiante = estudianteMap.getOrDefault(mat.getEstudianteCedula(), "Desconocido");
                    tableModelMat.addRow(new Object[]{
                            mat.getId(),
                            mat.getEstudianteCedula(),
                            nomEstudiante,
                            mat.getPeriodo(),
                            mat.getFecha(),
                            mat.getAsignaturasCodigos().size()
                    });
                }
            });
        }, "Error al cargar matrículas");
    }

    private void refreshEstudiantesCombo() {
        if (cbEstudianteMat == null) return;
        cbEstudianteMat.removeAllItems();
        cbEstudianteMat.addItem("--- Seleccione Estudiante ---");
        executeInBackground(() -> {
            List<Estudiante> estudiantes = controller.listarEstudiantes();
            SwingUtilities.invokeLater(() -> {
                for (Estudiante est : estudiantes) {
                    cbEstudianteMat.addItem(est);
                }
            });
        }, "Error al actualizar estudiantes en el combo de matrículas");
    }

    private void refreshAsignaturasList() {
        if (listModelAsignaturasMat == null) return;
        listModelAsignaturasMat.clear();
        executeInBackground(() -> {
            List<Asignatura> asignaturas = controller.listarAsignaturas();
            SwingUtilities.invokeLater(() -> {
                for (Asignatura asig : asignaturas) {
                    listModelAsignaturasMat.addElement(asig);
                }
            });
        }, "Error al actualizar listado de asignaturas");
    }

    private void seleccionarEstudianteEnComboMat(String cedula) {
        if (cbEstudianteMat == null) return;
        for (int i = 0; i < cbEstudianteMat.getItemCount(); i++) {
            Object obj = cbEstudianteMat.getItemAt(i);
            if (obj instanceof Estudiante) {
                Estudiante est = (Estudiante) obj;
                if (est.getCedula().equals(cedula)) {
                    cbEstudianteMat.setSelectedIndex(i);
                    return;
                }
            }
        }
        cbEstudianteMat.setSelectedIndex(0);
    }

    private void seleccionarMateriasEnJListMat(List<String> codigos) {
        if (lstAsignaturasMat == null || listModelAsignaturasMat == null) return;
        lstAsignaturasMat.clearSelection();
        List<Integer> indices = new ArrayList<>();
        for (String cod : codigos) {
            for (int i = 0; i < listModelAsignaturasMat.size(); i++) {
                Asignatura asig = listModelAsignaturasMat.getElementAt(i);
                if (asig.getCodigo().equals(cod)) {
                    indices.add(i);
                    break;
                }
            }
        }
        int[] arrIndices = new int[indices.size()];
        for (int i = 0; i < indices.size(); i++) {
            arrIndices[i] = indices.get(i);
        }
        lstAsignaturasMat.setSelectedIndices(arrIndices);
    }

    // ==========================================
    // MÓDULO REPORTES
    // ==========================================
    private void generarReporteEstudiantesPorAsignatura() {
        Object item = cbAsignaturaRep.getSelectedItem();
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
            final String finalPath = path;

            executeInBackground(() -> {
                controller.generarReporteEstudiantesPorAsignatura(finalPath, asig.getCodigo());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Reporte PDF generado correctamente.\nGuardado en: " + finalPath, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                });
            }, "Error al generar reporte de estudiantes");
        }
    }

    private void generarReporteAsignaturasPorDocente() {
        Object item = cbDocenteRep.getSelectedItem();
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
            final String finalPath = path;

            executeInBackground(() -> {
                controller.generarReporteAsignaturasPorDocente(finalPath, doc.getCedula());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Reporte PDF generado correctamente.\nGuardado en: " + finalPath, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                });
            }, "Error al generar reporte de asignaturas del docente");
        }
    }

    private void refreshAsignaturasComboRep() {
        if (cbAsignaturaRep == null) return;
        cbAsignaturaRep.removeAllItems();
        cbAsignaturaRep.addItem("--- Seleccione Asignatura ---");
        executeInBackground(() -> {
            List<Asignatura> lista = controller.listarAsignaturas();
            SwingUtilities.invokeLater(() -> {
                for (Asignatura asig : lista) {
                    cbAsignaturaRep.addItem(asig);
                }
            });
        }, "Error al actualizar combo de asignaturas");
    }

    private void refreshDocentesComboRep() {
        if (cbDocenteRep == null) return;
        cbDocenteRep.removeAllItems();
        cbDocenteRep.addItem("--- Seleccione Docente ---");
        executeInBackground(() -> {
            List<Docente> lista = controller.listarDocentes();
            SwingUtilities.invokeLater(() -> {
                for (Docente doc : lista) {
                    cbDocenteRep.addItem(doc);
                }
            });
        }, "Error al actualizar combo de docentes");
    }
    private void executeInBackground(RunnableWithExceptions task, String errorMessage) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            try {
                task.run();
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, errorMessage + ": " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                });
            }
        }).start();
    }

    @FunctionalInterface
    private interface RunnableWithExceptions {
        void run() throws Exception;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        tabbedPane = new javax.swing.JTabbedPane();
        tabEstudiantes = new javax.swing.JPanel();
        titlePanelEst = new javax.swing.JPanel();
        lblTitleEst = new javax.swing.JLabel();
        lblSubEst = new javax.swing.JLabel();
        formPanelEst = new javax.swing.JPanel();
        fieldsPanelEst = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtCedulaEst = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtNombreEst = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtApellidoEst = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtEmailEst = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtTelefonoEst = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtFechaNacimientoEst = new javax.swing.JTextField();
        btnPanelEst = new javax.swing.JPanel();
        btnRegistrarEst = new javax.swing.JButton();
        btnActualizarEst = new javax.swing.JButton();
        btnEliminarEst = new javax.swing.JButton();
        btnLimpiarEst = new javax.swing.JButton();
        mainTablePanelEst = new javax.swing.JPanel();
        searchPanelEst = new javax.swing.JPanel();
        lblBuscarEst = new javax.swing.JLabel();
        txtBuscarEst = new javax.swing.JTextField();
        btnBuscarEst = new javax.swing.JButton();
        scrollPaneEst = new javax.swing.JScrollPane();
        tblEstudiantes = new javax.swing.JTable();
        tabDocentes = new javax.swing.JPanel();
        titlePanelDoc = new javax.swing.JPanel();
        lblTitleDoc = new javax.swing.JLabel();
        lblSubDoc = new javax.swing.JLabel();
        formPanelDoc = new javax.swing.JPanel();
        fieldsPanelDoc = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        txtCedulaDoc = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtNombreDoc = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtApellidoDoc = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtEmailDoc = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtTelefonoDoc = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtEspecialidadDoc = new javax.swing.JTextField();
        btnPanelDoc = new javax.swing.JPanel();
        btnRegistrarDoc = new javax.swing.JButton();
        btnActualizarDoc = new javax.swing.JButton();
        btnEliminarDoc = new javax.swing.JButton();
        btnLimpiarDoc = new javax.swing.JButton();
        mainTablePanelDoc = new javax.swing.JPanel();
        searchPanelDoc = new javax.swing.JPanel();
        lblBuscarDoc = new javax.swing.JLabel();
        txtBuscarDoc = new javax.swing.JTextField();
        btnBuscarDoc = new javax.swing.JButton();
        scrollPaneDoc = new javax.swing.JScrollPane();
        tblDocentes = new javax.swing.JTable();
        tabAsignaturas = new javax.swing.JPanel();
        titlePanelAsig = new javax.swing.JPanel();
        lblTitleAsig = new javax.swing.JLabel();
        lblSubAsig = new javax.swing.JLabel();
        formPanelAsig = new javax.swing.JPanel();
        fieldsPanelAsig = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        txtCodigoAsig = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtNombreAsig = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        txtCreditosAsig = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        cbDocenteAsig = new javax.swing.JComboBox<>();
        btnPanelAsig = new javax.swing.JPanel();
        btnRegistrarAsig = new javax.swing.JButton();
        btnActualizarAsig = new javax.swing.JButton();
        btnEliminarAsig = new javax.swing.JButton();
        btnLimpiarAsig = new javax.swing.JButton();
        mainTablePanelAsig = new javax.swing.JPanel();
        searchPanelAsig = new javax.swing.JPanel();
        lblBuscarAsig = new javax.swing.JLabel();
        txtBuscarAsig = new javax.swing.JTextField();
        btnBuscarAsig = new javax.swing.JButton();
        scrollPaneAsigTab = new javax.swing.JScrollPane();
        tblAsignaturas = new javax.swing.JTable();
        tabMatriculas = new javax.swing.JPanel();
        titlePanelMat = new javax.swing.JPanel();
        lblTitleMat = new javax.swing.JLabel();
        lblSubMat = new javax.swing.JLabel();
        formPanelMat = new javax.swing.JPanel();
        formFieldsPanelMat = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        cbEstudianteMat = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        cbPeriodoMat = new javax.swing.JComboBox<>();
        jLabel19 = new javax.swing.JLabel();
        scrollPaneAsigMat = new javax.swing.JScrollPane();
        lstAsignaturasMat = new javax.swing.JList<>();
        btnPanelMat = new javax.swing.JPanel();
        btnMatricularMat = new javax.swing.JButton();
        btnPDFMat = new javax.swing.JButton();
        subBtnPanelMat = new javax.swing.JPanel();
        btnEliminarMat = new javax.swing.JButton();
        btnLimpiarMat = new javax.swing.JButton();
        mainTablePanelMat = new javax.swing.JPanel();
        scrollPaneMat = new javax.swing.JScrollPane();
        tblMatriculas = new javax.swing.JTable();
        tabReportes = new javax.swing.JPanel();
        titlePanelRep = new javax.swing.JPanel();
        lblTitleRep = new javax.swing.JLabel();
        lblSubRep = new javax.swing.JLabel();
        mainGridRep = new javax.swing.JPanel();
        panelRep1 = new javax.swing.JPanel();
        lblAsigInfo = new javax.swing.JLabel();
        cbAsignaturaRep = new javax.swing.JComboBox<>();
        btnGenRep1 = new javax.swing.JButton();
        panelRep2 = new javax.swing.JPanel();
        lblDocInfo = new javax.swing.JLabel();
        cbDocenteRep = new javax.swing.JComboBox<>();
        btnGenRep2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema de Gestión Académica - ESPE (MVC)");

        headerPanel.setBackground(new java.awt.Color(28, 54, 88));
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 20, 15, 20));
        headerPanel.setLayout(new java.awt.BorderLayout());

        lblLogo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblLogo.setForeground(new java.awt.Color(255, 255, 255));
        lblLogo.setText("SISTEMA DE GESTIÓN ACADÉMICA - ESPE");
        headerPanel.add(lblLogo, java.awt.BorderLayout.WEST);

        lblUser.setForeground(new java.awt.Color(192, 192, 192));
        lblUser.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblUser.setText("Alexis  ligña");
        headerPanel.add(lblUser, java.awt.BorderLayout.EAST);

        getContentPane().add(headerPanel, java.awt.BorderLayout.NORTH);

        tabbedPane.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N

        tabEstudiantes.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        tabEstudiantes.setLayout(new java.awt.BorderLayout(15, 15));

        titlePanelEst.setLayout(new java.awt.BorderLayout());

        lblTitleEst.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitleEst.setText("Gestión de Estudiantes");
        titlePanelEst.add(lblTitleEst, java.awt.BorderLayout.WEST);

        lblSubEst.setForeground(new java.awt.Color(128, 128, 128));
        lblSubEst.setText("Registre, modifique o elimine la información de los estudiantes.");
        titlePanelEst.add(lblSubEst, java.awt.BorderLayout.SOUTH);

        tabEstudiantes.add(titlePanelEst, java.awt.BorderLayout.NORTH);

        formPanelEst.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        formPanelEst.setPreferredSize(new java.awt.Dimension(320, 0));
        formPanelEst.setLayout(new java.awt.BorderLayout(0, 10));

        fieldsPanelEst.setLayout(new java.awt.GridLayout(12, 1, 5, 3));

        jLabel1.setText("Cédula:");
        fieldsPanelEst.add(jLabel1);
        fieldsPanelEst.add(txtCedulaEst);

        jLabel2.setText("Nombre:");
        fieldsPanelEst.add(jLabel2);
        fieldsPanelEst.add(txtNombreEst);

        jLabel3.setText("Apellido:");
        fieldsPanelEst.add(jLabel3);
        fieldsPanelEst.add(txtApellidoEst);

        jLabel4.setText("Correo Electrónico:");
        fieldsPanelEst.add(jLabel4);
        fieldsPanelEst.add(txtEmailEst);

        jLabel5.setText("Teléfono:");
        fieldsPanelEst.add(jLabel5);
        fieldsPanelEst.add(txtTelefonoEst);

        jLabel6.setText("Fecha de Nacimiento (AAAA-MM-DD):");
        fieldsPanelEst.add(jLabel6);
        fieldsPanelEst.add(txtFechaNacimientoEst);

        formPanelEst.add(fieldsPanelEst, java.awt.BorderLayout.CENTER);

        btnPanelEst.setOpaque(false);
        btnPanelEst.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnRegistrarEst.setText("Registrar");
        btnPanelEst.add(btnRegistrarEst);

        btnActualizarEst.setText("Modificar");
        btnPanelEst.add(btnActualizarEst);

        btnEliminarEst.setText("Eliminar");
        btnPanelEst.add(btnEliminarEst);

        btnLimpiarEst.setText("Limpiar");
        btnPanelEst.add(btnLimpiarEst);

        formPanelEst.add(btnPanelEst, java.awt.BorderLayout.SOUTH);

        tabEstudiantes.add(formPanelEst, java.awt.BorderLayout.WEST);

        mainTablePanelEst.setLayout(new java.awt.BorderLayout(10, 10));

        searchPanelEst.setLayout(new java.awt.BorderLayout(5, 0));

        lblBuscarEst.setText("Buscar (Cédula o Nombre/Apellido):");
        searchPanelEst.add(lblBuscarEst, java.awt.BorderLayout.WEST);
        searchPanelEst.add(txtBuscarEst, java.awt.BorderLayout.CENTER);

        btnBuscarEst.setText("Buscar");
        searchPanelEst.add(btnBuscarEst, java.awt.BorderLayout.EAST);

        mainTablePanelEst.add(searchPanelEst, java.awt.BorderLayout.NORTH);

        tblEstudiantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cédula", "Nombres", "Apellidos", "Email", "Teléfono", "Fecha Nac."
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPaneEst.setViewportView(tblEstudiantes);

        mainTablePanelEst.add(scrollPaneEst, java.awt.BorderLayout.CENTER);

        tabEstudiantes.add(mainTablePanelEst, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Estudiantes", tabEstudiantes);

        tabDocentes.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        tabDocentes.setLayout(new java.awt.BorderLayout(15, 15));

        titlePanelDoc.setLayout(new java.awt.BorderLayout());

        lblTitleDoc.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitleDoc.setText("Gestión de Docentes");
        titlePanelDoc.add(lblTitleDoc, java.awt.BorderLayout.WEST);

        lblSubDoc.setForeground(new java.awt.Color(128, 128, 128));
        lblSubDoc.setText("Registre, modifique o elimine la información de los docentes.");
        titlePanelDoc.add(lblSubDoc, java.awt.BorderLayout.SOUTH);

        tabDocentes.add(titlePanelDoc, java.awt.BorderLayout.NORTH);

        formPanelDoc.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        formPanelDoc.setPreferredSize(new java.awt.Dimension(320, 0));
        formPanelDoc.setLayout(new java.awt.BorderLayout(0, 10));

        fieldsPanelDoc.setLayout(new java.awt.GridLayout(12, 1, 5, 3));

        jLabel7.setText("Cédula:");
        fieldsPanelDoc.add(jLabel7);
        fieldsPanelDoc.add(txtCedulaDoc);

        jLabel8.setText("Nombre:");
        fieldsPanelDoc.add(jLabel8);
        fieldsPanelDoc.add(txtNombreDoc);

        jLabel9.setText("Apellido:");
        fieldsPanelDoc.add(jLabel9);
        fieldsPanelDoc.add(txtApellidoDoc);

        jLabel10.setText("Correo Electrónico:");
        fieldsPanelDoc.add(jLabel10);
        fieldsPanelDoc.add(txtEmailDoc);

        jLabel11.setText("Teléfono:");
        fieldsPanelDoc.add(jLabel11);
        fieldsPanelDoc.add(txtTelefonoDoc);

        jLabel12.setText("Especialidad:");
        fieldsPanelDoc.add(jLabel12);
        fieldsPanelDoc.add(txtEspecialidadDoc);

        formPanelDoc.add(fieldsPanelDoc, java.awt.BorderLayout.CENTER);

        btnPanelDoc.setOpaque(false);
        btnPanelDoc.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnRegistrarDoc.setText("Registrar");
        btnPanelDoc.add(btnRegistrarDoc);

        btnActualizarDoc.setText("Modificar");
        btnPanelDoc.add(btnActualizarDoc);

        btnEliminarDoc.setText("Eliminar");
        btnPanelDoc.add(btnEliminarDoc);

        btnLimpiarDoc.setText("Limpiar");
        btnPanelDoc.add(btnLimpiarDoc);

        formPanelDoc.add(btnPanelDoc, java.awt.BorderLayout.SOUTH);

        tabDocentes.add(formPanelDoc, java.awt.BorderLayout.WEST);

        mainTablePanelDoc.setLayout(new java.awt.BorderLayout(10, 10));

        searchPanelDoc.setLayout(new java.awt.BorderLayout(5, 0));

        lblBuscarDoc.setText("Buscar (Cédula o Nombre/Apellido):");
        searchPanelDoc.add(lblBuscarDoc, java.awt.BorderLayout.WEST);
        searchPanelDoc.add(txtBuscarDoc, java.awt.BorderLayout.CENTER);

        btnBuscarDoc.setText("Buscar");
        searchPanelDoc.add(btnBuscarDoc, java.awt.BorderLayout.EAST);

        mainTablePanelDoc.add(searchPanelDoc, java.awt.BorderLayout.NORTH);

        tblDocentes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cédula", "Nombres", "Apellidos", "Email", "Teléfono", "Especialidad"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPaneDoc.setViewportView(tblDocentes);

        mainTablePanelDoc.add(scrollPaneDoc, java.awt.BorderLayout.CENTER);

        tabDocentes.add(mainTablePanelDoc, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Docentes", tabDocentes);

        tabAsignaturas.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        tabAsignaturas.setLayout(new java.awt.BorderLayout(15, 15));

        titlePanelAsig.setLayout(new java.awt.BorderLayout());

        lblTitleAsig.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitleAsig.setText("Gestión de Asignaturas");
        titlePanelAsig.add(lblTitleAsig, java.awt.BorderLayout.WEST);

        lblSubAsig.setForeground(new java.awt.Color(128, 128, 128));
        lblSubAsig.setText("Registre, modifique o elimine asignaturas y asigne docentes.");
        titlePanelAsig.add(lblSubAsig, java.awt.BorderLayout.SOUTH);

        tabAsignaturas.add(titlePanelAsig, java.awt.BorderLayout.NORTH);

        formPanelAsig.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        formPanelAsig.setPreferredSize(new java.awt.Dimension(320, 0));
        formPanelAsig.setLayout(new java.awt.BorderLayout(0, 10));

        fieldsPanelAsig.setLayout(new java.awt.GridLayout(8, 1, 5, 3));

        jLabel13.setText("Código:");
        fieldsPanelAsig.add(jLabel13);
        fieldsPanelAsig.add(txtCodigoAsig);

        jLabel14.setText("Nombre de Asignatura:");
        fieldsPanelAsig.add(jLabel14);
        fieldsPanelAsig.add(txtNombreAsig);

        jLabel15.setText("Créditos:");
        fieldsPanelAsig.add(jLabel15);
        fieldsPanelAsig.add(txtCreditosAsig);

        jLabel16.setText("Docente Responsable:");
        fieldsPanelAsig.add(jLabel16);

        fieldsPanelAsig.add(cbDocenteAsig);

        formPanelAsig.add(fieldsPanelAsig, java.awt.BorderLayout.CENTER);

        btnPanelAsig.setOpaque(false);
        btnPanelAsig.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnRegistrarAsig.setText("Registrar");
        btnPanelAsig.add(btnRegistrarAsig);

        btnActualizarAsig.setText("Modificar");
        btnPanelAsig.add(btnActualizarAsig);

        btnEliminarAsig.setText("Eliminar");
        btnPanelAsig.add(btnEliminarAsig);

        btnLimpiarAsig.setText("Limpiar");
        btnPanelAsig.add(btnLimpiarAsig);

        formPanelAsig.add(btnPanelAsig, java.awt.BorderLayout.SOUTH);

        tabAsignaturas.add(formPanelAsig, java.awt.BorderLayout.WEST);

        mainTablePanelAsig.setLayout(new java.awt.BorderLayout(10, 10));

        searchPanelAsig.setLayout(new java.awt.BorderLayout(5, 0));

        lblBuscarAsig.setText("Buscar (Cédigo o Nombre):");
        searchPanelAsig.add(lblBuscarAsig, java.awt.BorderLayout.WEST);
        searchPanelAsig.add(txtBuscarAsig, java.awt.BorderLayout.CENTER);

        btnBuscarAsig.setText("Buscar");
        searchPanelAsig.add(btnBuscarAsig, java.awt.BorderLayout.EAST);

        mainTablePanelAsig.add(searchPanelAsig, java.awt.BorderLayout.NORTH);

        tblAsignaturas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Asignatura", "Créditos", "Docente Cédula", "Docente Asignado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPaneAsigTab.setViewportView(tblAsignaturas);

        mainTablePanelAsig.add(scrollPaneAsigTab, java.awt.BorderLayout.CENTER);

        tabAsignaturas.add(mainTablePanelAsig, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Asignaturas", tabAsignaturas);

        tabMatriculas.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        tabMatriculas.setLayout(new java.awt.BorderLayout(15, 15));

        titlePanelMat.setLayout(new java.awt.BorderLayout());

        lblTitleMat.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitleMat.setText("Matrícula de Estudiantes");
        titlePanelMat.add(lblTitleMat, java.awt.BorderLayout.WEST);

        lblSubMat.setForeground(new java.awt.Color(128, 128, 128));
        lblSubMat.setText("Matricule estudiantes en múltiples materias y genere su historial académico PDF.");
        titlePanelMat.add(lblSubMat, java.awt.BorderLayout.SOUTH);

        tabMatriculas.add(titlePanelMat, java.awt.BorderLayout.NORTH);

        formPanelMat.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        formPanelMat.setPreferredSize(new java.awt.Dimension(340, 0));
        formPanelMat.setLayout(new java.awt.BorderLayout(0, 10));

        formFieldsPanelMat.setLayout(new java.awt.GridLayout(5, 1, 0, 5));

        jLabel17.setText("Seleccione Estudiante:");
        formFieldsPanelMat.add(jLabel17);

        formFieldsPanelMat.add(cbEstudianteMat);

        jLabel18.setText("Periodo Académico:");
        formFieldsPanelMat.add(jLabel18);

        formFieldsPanelMat.add(cbPeriodoMat);

        jLabel19.setText("Seleccione Materias (Use Ctrl para seleccionar varias):");
        formFieldsPanelMat.add(jLabel19);

        formPanelMat.add(formFieldsPanelMat, java.awt.BorderLayout.NORTH);

        scrollPaneAsigMat.setViewportView(lstAsignaturasMat);

        formPanelMat.add(scrollPaneAsigMat, java.awt.BorderLayout.CENTER);

        btnPanelMat.setLayout(new java.awt.GridLayout(3, 1, 0, 8));

        btnMatricularMat.setText("Registrar / Actualizar Matrícula");
        btnPanelMat.add(btnMatricularMat);

        btnPDFMat.setText("Generar PDF Historial");
        btnPanelMat.add(btnPDFMat);

        subBtnPanelMat.setOpaque(false);
        subBtnPanelMat.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        btnEliminarMat.setText("Eliminar Matrícula");
        subBtnPanelMat.add(btnEliminarMat);

        btnLimpiarMat.setText("Limpiar Selección");
        subBtnPanelMat.add(btnLimpiarMat);

        btnPanelMat.add(subBtnPanelMat);

        formPanelMat.add(btnPanelMat, java.awt.BorderLayout.SOUTH);

        tabMatriculas.add(formPanelMat, java.awt.BorderLayout.WEST);

        mainTablePanelMat.setBorder(javax.swing.BorderFactory.createTitledBorder("Matrículas Registradas"));
        mainTablePanelMat.setLayout(new java.awt.BorderLayout(10, 10));

        tblMatriculas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Matrícula", "Cédula", "Estudiante", "Periodo", "Fecha", "Cant. Materias"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPaneMat.setViewportView(tblMatriculas);

        mainTablePanelMat.add(scrollPaneMat, java.awt.BorderLayout.CENTER);

        tabMatriculas.add(mainTablePanelMat, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Matrículas", tabMatriculas);

        tabReportes.setBorder(javax.swing.BorderFactory.createEmptyBorder(30, 30, 30, 30));
        tabReportes.setLayout(new java.awt.BorderLayout(20, 20));

        titlePanelRep.setLayout(new java.awt.BorderLayout());

        lblTitleRep.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitleRep.setText("Consultas y Reportes en PDF");
        titlePanelRep.add(lblTitleRep, java.awt.BorderLayout.NORTH);

        lblSubRep.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubRep.setForeground(new java.awt.Color(128, 128, 128));
        lblSubRep.setText("Genere reportes institucionales en formato PDF.");
        titlePanelRep.add(lblSubRep, java.awt.BorderLayout.SOUTH);

        tabReportes.add(titlePanelRep, java.awt.BorderLayout.NORTH);

        mainGridRep.setLayout(new java.awt.GridLayout(1, 2, 20, 20));

        panelRep1.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        panelRep1.setLayout(new java.awt.GridLayout(3, 1, 0, 10));

        lblAsigInfo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAsigInfo.setText("Seleccione una Asignatura:");
        panelRep1.add(lblAsigInfo);

        panelRep1.add(cbAsignaturaRep);

        btnGenRep1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGenRep1.setText("Generar Reporte de Estudiantes (PDF)");
        panelRep1.add(btnGenRep1);

        mainGridRep.add(panelRep1);

        panelRep2.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        panelRep2.setLayout(new java.awt.GridLayout(3, 1, 0, 10));

        lblDocInfo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDocInfo.setText("Seleccione un Docente:");
        panelRep2.add(lblDocInfo);

        panelRep2.add(cbDocenteRep);

        btnGenRep2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGenRep2.setText("Generar Reporte de Asignaturas (PDF)");
        panelRep2.add(btnGenRep2);

        mainGridRep.add(panelRep2);

        tabReportes.add(mainGridRep, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Consultas y Reportes", tabReportes);

        getContentPane().add(tabbedPane, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizarAsig;
    private javax.swing.JButton btnActualizarDoc;
    private javax.swing.JButton btnActualizarEst;
    private javax.swing.JButton btnBuscarAsig;
    private javax.swing.JButton btnBuscarDoc;
    private javax.swing.JButton btnBuscarEst;
    private javax.swing.JButton btnEliminarAsig;
    private javax.swing.JButton btnEliminarDoc;
    private javax.swing.JButton btnEliminarEst;
    private javax.swing.JButton btnEliminarMat;
    private javax.swing.JButton btnGenRep1;
    private javax.swing.JButton btnGenRep2;
    private javax.swing.JButton btnLimpiarAsig;
    private javax.swing.JButton btnLimpiarDoc;
    private javax.swing.JButton btnLimpiarEst;
    private javax.swing.JButton btnLimpiarMat;
    private javax.swing.JButton btnMatricularMat;
    private javax.swing.JButton btnPDFMat;
    private javax.swing.JPanel btnPanelAsig;
    private javax.swing.JPanel btnPanelDoc;
    private javax.swing.JPanel btnPanelEst;
    private javax.swing.JPanel btnPanelMat;
    private javax.swing.JButton btnRegistrarAsig;
    private javax.swing.JButton btnRegistrarDoc;
    private javax.swing.JButton btnRegistrarEst;
    private javax.swing.JComboBox<Object> cbAsignaturaRep;
    private javax.swing.JComboBox<Object> cbDocenteAsig;
    private javax.swing.JComboBox<Object> cbDocenteRep;
    private javax.swing.JComboBox<Object> cbEstudianteMat;
    private javax.swing.JComboBox<String> cbPeriodoMat;
    private javax.swing.JPanel fieldsPanelAsig;
    private javax.swing.JPanel fieldsPanelDoc;
    private javax.swing.JPanel fieldsPanelEst;
    private javax.swing.JPanel formFieldsPanelMat;
    private javax.swing.JPanel formPanelAsig;
    private javax.swing.JPanel formPanelDoc;
    private javax.swing.JPanel formPanelEst;
    private javax.swing.JPanel formPanelMat;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblAsigInfo;
    private javax.swing.JLabel lblBuscarAsig;
    private javax.swing.JLabel lblBuscarDoc;
    private javax.swing.JLabel lblBuscarEst;
    private javax.swing.JLabel lblDocInfo;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblSubAsig;
    private javax.swing.JLabel lblSubDoc;
    private javax.swing.JLabel lblSubEst;
    private javax.swing.JLabel lblSubMat;
    private javax.swing.JLabel lblSubRep;
    private javax.swing.JLabel lblTitleAsig;
    private javax.swing.JLabel lblTitleDoc;
    private javax.swing.JLabel lblTitleEst;
    private javax.swing.JLabel lblTitleMat;
    private javax.swing.JLabel lblTitleRep;
    private javax.swing.JLabel lblUser;
    private javax.swing.JList<Asignatura> lstAsignaturasMat;
    private javax.swing.JPanel mainGridRep;
    private javax.swing.JPanel mainTablePanelAsig;
    private javax.swing.JPanel mainTablePanelDoc;
    private javax.swing.JPanel mainTablePanelEst;
    private javax.swing.JPanel mainTablePanelMat;
    private javax.swing.JPanel panelRep1;
    private javax.swing.JPanel panelRep2;
    private javax.swing.JScrollPane scrollPaneAsigMat;
    private javax.swing.JScrollPane scrollPaneAsigTab;
    private javax.swing.JScrollPane scrollPaneDoc;
    private javax.swing.JScrollPane scrollPaneEst;
    private javax.swing.JScrollPane scrollPaneMat;
    private javax.swing.JPanel searchPanelAsig;
    private javax.swing.JPanel searchPanelDoc;
    private javax.swing.JPanel searchPanelEst;
    private javax.swing.JPanel subBtnPanelMat;
    private javax.swing.JPanel tabAsignaturas;
    private javax.swing.JPanel tabDocentes;
    private javax.swing.JPanel tabEstudiantes;
    private javax.swing.JPanel tabMatriculas;
    private javax.swing.JPanel tabReportes;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JTable tblAsignaturas;
    private javax.swing.JTable tblDocentes;
    private javax.swing.JTable tblEstudiantes;
    private javax.swing.JTable tblMatriculas;
    private javax.swing.JPanel titlePanelAsig;
    private javax.swing.JPanel titlePanelDoc;
    private javax.swing.JPanel titlePanelEst;
    private javax.swing.JPanel titlePanelMat;
    private javax.swing.JPanel titlePanelRep;
    private javax.swing.JTextField txtApellidoDoc;
    private javax.swing.JTextField txtApellidoEst;
    private javax.swing.JTextField txtBuscarAsig;
    private javax.swing.JTextField txtBuscarDoc;
    private javax.swing.JTextField txtBuscarEst;
    private javax.swing.JTextField txtCedulaDoc;
    private javax.swing.JTextField txtCedulaEst;
    private javax.swing.JTextField txtCodigoAsig;
    private javax.swing.JTextField txtCreditosAsig;
    private javax.swing.JTextField txtEmailDoc;
    private javax.swing.JTextField txtEmailEst;
    private javax.swing.JTextField txtEspecialidadDoc;
    private javax.swing.JTextField txtFechaNacimientoEst;
    private javax.swing.JTextField txtNombreAsig;
    private javax.swing.JTextField txtNombreDoc;
    private javax.swing.JTextField txtNombreEst;
    private javax.swing.JTextField txtTelefonoDoc;
    private javax.swing.JTextField txtTelefonoEst;
    // End of variables declaration//GEN-END:variables
}
