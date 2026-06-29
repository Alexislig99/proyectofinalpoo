package proyectofinal.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import proyectofinal.dao.*;
import proyectofinal.exceptions.*;
import proyectofinal.factory.PersonaFactory;
import proyectofinal.model.*;
import proyectofinal.util.DataValidator;
import proyectofinal.util.PDFReportGenerator;

public class AcademicoController {
    private final DAO<Estudiante> estudianteDAO;
    private final DAO<Docente> docenteDAO;
    private final DAO<Asignatura> asignaturaDAO;
    private final DAO<Matricula> matriculaDAO;

    public AcademicoController() throws DatabaseException {
        this.estudianteDAO = new EstudianteDAOImpl();
        this.docenteDAO = new DocenteDAOImpl();
        this.asignaturaDAO = new AsignaturaDAOImpl();
        this.matriculaDAO = new MatriculaDAOImpl();
    }

    // ==========================================
    // GESTIÓN DE ESTUDIANTES
    // ==========================================
    public void registrarEstudiante(String cedula, String nombre, String apellido, String email, 
                                     String telefono, String fechaNacimiento) throws AcademicoException {
        // Validar datos
        DataValidator.validarCedulaEcuatoriana(cedula);
        DataValidator.validarNoVacio(nombre, "Nombre");
        DataValidator.validarNoVacio(apellido, "Apellido");
        DataValidator.validarEmail(email);
        DataValidator.validarNoVacio(telefono, "Teléfono");
        DataValidator.validarNoVacio(fechaNacimiento, "Fecha de Nacimiento");

        // Crear usando Fábrica
        Persona estudiante = PersonaFactory.crearPersona("estudiante", cedula, nombre, apellido, email, telefono, fechaNacimiento);
        estudianteDAO.guardar((Estudiante) estudiante);
    }

    public void actualizarEstudiante(String cedula, String nombre, String apellido, String email, 
                                       String telefono, String fechaNacimiento) throws AcademicoException {
        // Validar datos
        DataValidator.validarCedulaEcuatoriana(cedula);
        DataValidator.validarNoVacio(nombre, "Nombre");
        DataValidator.validarNoVacio(apellido, "Apellido");
        DataValidator.validarEmail(email);
        DataValidator.validarNoVacio(telefono, "Teléfono");
        DataValidator.validarNoVacio(fechaNacimiento, "Fecha de Nacimiento");

        // Buscar estudiante actual
        Estudiante est = estudianteDAO.obtener(cedula);
        if (est == null) {
            throw new EntityNotFoundException("No se encontró el estudiante con cédula: " + cedula);
        }

        est.setNombre(nombre);
        est.setApellido(apellido);
        est.setEmail(email);
        est.setTelefono(telefono);
        est.setFechaNacimiento(fechaNacimiento);

        estudianteDAO.actualizar(est);
    }

    public void eliminarEstudiante(String cedula) throws AcademicoException {
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new ValidationException("Debe seleccionar o ingresar la cédula del estudiante a eliminar.");
        }
        
        Estudiante est = estudianteDAO.obtener(cedula);
        if (est == null) {
            throw new EntityNotFoundException("No se encontró el estudiante con cédula: " + cedula);
        }

        // Verificar si tiene matrículas asociadas antes de eliminar (integridad referencial manual)
        List<Matricula> matriculas = matriculaDAO.obtenerTodos();
        for (Matricula m : matriculas) {
            if (m.getEstudianteCedula().equals(cedula)) {
                throw new ValidationException("No se puede eliminar el estudiante ya que tiene matrículas registradas.");
            }
        }

        estudianteDAO.eliminar(cedula);
    }

    public List<Estudiante> listarEstudiantes() throws AcademicoException {
        return estudianteDAO.obtenerTodos();
    }

    public Estudiante buscarEstudiante(String cedula) throws AcademicoException {
        Estudiante est = estudianteDAO.obtener(cedula);
        if (est == null) {
            throw new EntityNotFoundException("No se encontró el estudiante con cédula: " + cedula);
        }
        return est;
    }

    // ==========================================
    // GESTIÓN DE DOCENTES
    // ==========================================
    public void registrarDocente(String cedula, String nombre, String apellido, String email, 
                                  String telefono, String especialidad) throws AcademicoException {
        DataValidator.validarCedulaEcuatoriana(cedula);
        DataValidator.validarNoVacio(nombre, "Nombre");
        DataValidator.validarNoVacio(apellido, "Apellido");
        DataValidator.validarEmail(email);
        DataValidator.validarNoVacio(telefono, "Teléfono");
        DataValidator.validarNoVacio(especialidad, "Especialidad");

        Persona docente = PersonaFactory.crearPersona("docente", cedula, nombre, apellido, email, telefono, especialidad);
        docenteDAO.guardar((Docente) docente);
    }

    public void actualizarDocente(String cedula, String nombre, String apellido, String email, 
                                    String telefono, String especialidad) throws AcademicoException {
        DataValidator.validarCedulaEcuatoriana(cedula);
        DataValidator.validarNoVacio(nombre, "Nombre");
        DataValidator.validarNoVacio(apellido, "Apellido");
        DataValidator.validarEmail(email);
        DataValidator.validarNoVacio(telefono, "Teléfono");
        DataValidator.validarNoVacio(especialidad, "Especialidad");

        Docente doc = docenteDAO.obtener(cedula);
        if (doc == null) {
            throw new EntityNotFoundException("No se encontró el docente con cédula: " + cedula);
        }

        doc.setNombre(nombre);
        doc.setApellido(apellido);
        doc.setEmail(email);
        doc.setTelefono(telefono);
        doc.setEspecialidad(especialidad);

        docenteDAO.actualizar(doc);
    }

    public void eliminarDocente(String cedula) throws AcademicoException {
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new ValidationException("Debe seleccionar o ingresar la cédula del docente a eliminar.");
        }

        Docente doc = docenteDAO.obtener(cedula);
        if (doc == null) {
            throw new EntityNotFoundException("No se encontró el docente con cédula: " + cedula);
        }

        // Verificar si está asignado a alguna materia
        List<Asignatura> asignaturas = asignaturaDAO.obtenerTodos();
        for (Asignatura asig : asignaturas) {
            if (cedula.equals(asig.getDocenteCedula())) {
                throw new ValidationException("No se puede eliminar el docente porque está asignado a la asignatura: " + asig.getNombre());
            }
        }

        docenteDAO.eliminar(cedula);
    }

    public List<Docente> listarDocentes() throws AcademicoException {
        return docenteDAO.obtenerTodos();
    }

    public Docente buscarDocente(String cedula) throws AcademicoException {
        Docente doc = docenteDAO.obtener(cedula);
        if (doc == null) {
            throw new EntityNotFoundException("No se encontró el docente con cédula: " + cedula);
        }
        return doc;
    }

    // ==========================================
    // GESTIÓN DE ASIGNATURAS
    // ==========================================
    public void registrarAsignatura(String codigo, String nombre, String creditosStr, String docenteCedula) throws AcademicoException {
        DataValidator.validarNoVacio(codigo, "Código de Asignatura");
        DataValidator.validarNoVacio(nombre, "Nombre de Asignatura");
        int creditos = DataValidator.validarEntero(creditosStr, "Créditos");

        if (docenteCedula != null && !docenteCedula.isEmpty()) {
            Docente doc = docenteDAO.obtener(docenteCedula);
            if (doc == null) {
                throw new EntityNotFoundException("El docente seleccionado no existe.");
            }
        } else {
            docenteCedula = ""; // Valor vacío
        }

        Asignatura asig = new Asignatura(codigo.trim().toUpperCase(), nombre, creditos, docenteCedula);
        asignaturaDAO.guardar(asig);
    }

    public void actualizarAsignatura(String codigo, String nombre, String creditosStr, String docenteCedula) throws AcademicoException {
        DataValidator.validarNoVacio(codigo, "Código de Asignatura");
        DataValidator.validarNoVacio(nombre, "Nombre de Asignatura");
        int creditos = DataValidator.validarEntero(creditosStr, "Créditos");

        Asignatura asig = asignaturaDAO.obtener(codigo);
        if (asig == null) {
            throw new EntityNotFoundException("No se encontró la asignatura con código: " + codigo);
        }

        if (docenteCedula != null && !docenteCedula.isEmpty()) {
            Docente doc = docenteDAO.obtener(docenteCedula);
            if (doc == null) {
                throw new EntityNotFoundException("El docente asignado no existe.");
            }
        } else {
            docenteCedula = "";
        }

        asig.setNombre(nombre);
        asig.setCreditos(creditos);
        asig.setDocenteCedula(docenteCedula);

        asignaturaDAO.actualizar(asig);
    }

    public void eliminarAsignatura(String codigo) throws AcademicoException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidationException("Debe seleccionar una asignatura para eliminar.");
        }

        Asignatura asig = asignaturaDAO.obtener(codigo);
        if (asig == null) {
            throw new EntityNotFoundException("No se encontró la asignatura con código: " + codigo);
        }

        // Verificar si hay matrículas que utilicen esta materia
        List<Matricula> matriculas = matriculaDAO.obtenerTodos();
        for (Matricula m : matriculas) {
            if (m.getAsignaturasCodigos().contains(codigo)) {
                throw new ValidationException("No se puede eliminar la asignatura porque ya hay estudiantes matriculados en ella.");
            }
        }

        asignaturaDAO.eliminar(codigo);
    }

    public List<Asignatura> listarAsignaturas() throws AcademicoException {
        return asignaturaDAO.obtenerTodos();
    }

    // ==========================================
    // PROCESO DE MATRÍCULAS
    // ==========================================
    public void matricularEstudiante(String estudianteCedula, String periodo, List<String> asignaturasCodigos) throws AcademicoException {
        DataValidator.validarCedulaEcuatoriana(estudianteCedula);
        DataValidator.validarNoVacio(periodo, "Periodo Académico");
        
        if (asignaturasCodigos == null || asignaturasCodigos.isEmpty()) {
            throw new ValidationException("Debe seleccionar al menos una asignatura para matricular.");
        }

        // Verificar que el estudiante existe
        Estudiante est = estudianteDAO.obtener(estudianteCedula);
        if (est == null) {
            throw new EntityNotFoundException("El estudiante con cédula " + estudianteCedula + " no existe.");
        }

        // Verificar que todas las materias existen
        for (String cod : asignaturasCodigos) {
            Asignatura asig = asignaturaDAO.obtener(cod);
            if (asig == null) {
                throw new EntityNotFoundException("La asignatura con código " + cod + " no existe.");
            }
        }

        // Verificar si el estudiante ya está matriculado en este periodo
        List<Matricula> matriculas = matriculaDAO.obtenerTodos();
        for (Matricula m : matriculas) {
            if (m.getEstudianteCedula().equals(estudianteCedula) && m.getPeriodo().equalsIgnoreCase(periodo)) {
                // Actualizar matrícula existente en lugar de duplicar, o lanzar error
                m.setAsignaturasCodigos(asignaturasCodigos);
                m.setFecha(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
                matriculaDAO.actualizar(m);
                return;
            }
        }

        // Si no está matriculado, crear nueva
        String fecha = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        Matricula matricula = new Matricula("", estudianteCedula, periodo, fecha, asignaturasCodigos);
        matriculaDAO.guardar(matricula);
    }

    public List<Matricula> listarMatriculas() throws AcademicoException {
        return matriculaDAO.obtenerTodos();
    }

    public void eliminarMatricula(String id) throws AcademicoException {
        matriculaDAO.eliminar(id);
    }

    // ==========================================
    // REPORTES PDF
    // ==========================================
    public void generarReporteHistorial(String filePath, String estudianteCedula, String periodo) throws AcademicoException {
        try {
            Estudiante est = estudianteDAO.obtener(estudianteCedula);
            if (est == null) {
                throw new EntityNotFoundException("No existe el estudiante con cédula: " + estudianteCedula);
            }

            // Buscar la matrícula para ese estudiante en ese periodo
            Matricula mat = null;
            List<Matricula> todas = matriculaDAO.obtenerTodos();
            for (Matricula m : todas) {
                if (m.getEstudianteCedula().equals(estudianteCedula) && m.getPeriodo().equalsIgnoreCase(periodo)) {
                    mat = m;
                    break;
                }
            }

            if (mat == null) {
                throw new EntityNotFoundException("El estudiante no cuenta con matrícula registrada para el periodo: " + periodo);
            }

            // Obtener asignaturas
            List<Asignatura> asignaturasList = new ArrayList<>();
            for (String cod : mat.getAsignaturasCodigos()) {
                Asignatura asig = asignaturaDAO.obtener(cod);
                if (asig != null) {
                    asignaturasList.add(asig);
                }
            }

            PDFReportGenerator.generarHistorialAcademico(filePath, est, mat, asignaturasList);
        } catch (AcademicoException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Error general al generar el reporte PDF: " + e.getMessage(), e);
        }
    }

    public void generarReporteEstudiantesPorAsignatura(String filePath, String asignaturaCodigo) throws AcademicoException {
        try {
            Asignatura asig = asignaturaDAO.obtener(asignaturaCodigo);
            if (asig == null) {
                throw new EntityNotFoundException("No existe la asignatura con código: " + asignaturaCodigo);
            }

            // Buscar estudiantes matriculados en esta asignatura
            List<Estudiante> inscritos = new ArrayList<>();
            List<Matricula> matriculas = matriculaDAO.obtenerTodos();
            for (Matricula m : matriculas) {
                if (m.getAsignaturasCodigos().contains(asignaturaCodigo)) {
                    Estudiante est = estudianteDAO.obtener(m.getEstudianteCedula());
                    if (est != null) {
                        inscritos.add(est);
                    }
                }
            }

            PDFReportGenerator.generarListadoEstudiantesPorAsignatura(filePath, asig, inscritos);
        } catch (AcademicoException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Error al generar listado de estudiantes: " + e.getMessage(), e);
        }
    }

    public void generarReporteAsignaturasPorDocente(String filePath, String docenteCedula) throws AcademicoException {
        try {
            Docente doc = docenteDAO.obtener(docenteCedula);
            if (doc == null) {
                throw new EntityNotFoundException("No existe el docente con cédula: " + docenteCedula);
            }

            // Buscar asignaturas del docente
            List<Asignatura> asignadas = new ArrayList<>();
            List<Asignatura> allAsig = asignaturaDAO.obtenerTodos();
            for (Asignatura asig : allAsig) {
                if (docenteCedula.equals(asig.getDocenteCedula())) {
                    asignadas.add(asig);
                }
            }

            PDFReportGenerator.generarListadoAsignaturasPorDocente(filePath, doc, asignadas);
        } catch (AcademicoException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Error al generar listado de asignaturas del docente: " + e.getMessage(), e);
        }
    }
}
