package proyectofinal.util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import proyectofinal.model.Asignatura;
import proyectofinal.model.Docente;
import proyectofinal.model.Estudiante;
import proyectofinal.model.Matricula;

public class PDFReportGenerator {

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(28, 54, 88));
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(70, 70, 70));
    private static final Font TABLE_HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
    private static final Font BOLD_BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
    private static final Font FOOTER_FONT = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);

    private static void agregarCabecera(Document document, String tituloReporte) throws Exception {
        // Título Principal
        Paragraph p1 = new Paragraph("UNIVERSIDAD DE LAS FUERZAS ARMADAS - ESPE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(28, 54, 88)));
        p1.setAlignment(Element.ALIGN_CENTER);
        document.add(p1);

        Paragraph p2 = new Paragraph("Sistema de Gestión Académica", FontFactory.getFont(FontFactory.HELVETICA, 11, new Color(100, 100, 100)));
        p2.setAlignment(Element.ALIGN_CENTER);
        document.add(p2);

        // Separador
        Paragraph separator = new Paragraph("______________________________________________________________________________", FontFactory.getFont(FontFactory.HELVETICA, 10, Color.LIGHT_GRAY));
        separator.setAlignment(Element.ALIGN_CENTER);
        separator.setSpacingAfter(15);
        document.add(separator);

        // Título del Reporte
        Paragraph p3 = new Paragraph(tituloReporte.toUpperCase(), TITLE_FONT);
        p3.setAlignment(Element.ALIGN_LEFT);
        p3.setSpacingAfter(10);
        document.add(p3);

        // Fecha de generación
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        Paragraph pFecha = new Paragraph("Fecha de generación: " + fecha, FOOTER_FONT);
        pFecha.setAlignment(Element.ALIGN_RIGHT);
        pFecha.setSpacingAfter(15);
        document.add(pFecha);
    }

    private static void agregarPieDePagina(Document document) throws Exception {
        Paragraph pie = new Paragraph("\n\nReporte generado de forma automática por el Sistema Académico ESPE.", FOOTER_FONT);
        pie.setAlignment(Element.ALIGN_CENTER);
        document.add(pie);
    }

    /**
     * Reporte 1: Historial Académico de un Estudiante.
     */
    public static void generarHistorialAcademico(String filePath, Estudiante estudiante, Matricula matricula, List<Asignatura> asignaturas) throws Exception {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        agregarCabecera(document, "Historial Académico de Matrícula");

        // Sección Información del Estudiante
        Paragraph sub1 = new Paragraph("Información del Estudiante", SUBTITLE_FONT);
        sub1.setSpacingAfter(8);
        document.add(sub1);

        PdfPTable infoEstudiante = new PdfPTable(2);
        infoEstudiante.setWidthPercentage(100);
        infoEstudiante.setSpacingAfter(15);

        infoEstudiante.addCell(crearCeldaClave("Nombre Completo:"));
        infoEstudiante.addCell(crearCeldaValor(estudiante.getApellido() + " " + estudiante.getNombre()));
        
        infoEstudiante.addCell(crearCeldaClave("Cédula:"));
        infoEstudiante.addCell(crearCeldaValor(estudiante.getCedula()));

        infoEstudiante.addCell(crearCeldaClave("Email:"));
        infoEstudiante.addCell(crearCeldaValor(estudiante.getEmail()));

        infoEstudiante.addCell(crearCeldaClave("Teléfono:"));
        infoEstudiante.addCell(crearCeldaValor(estudiante.getTelefono()));

        infoEstudiante.addCell(crearCeldaClave("Fecha Nacimiento:"));
        infoEstudiante.addCell(crearCeldaValor(estudiante.getFechaNacimiento()));

        document.add(infoEstudiante);

        // Detalles de Matrícula
        Paragraph sub2 = new Paragraph("Detalles del Periodo Académico", SUBTITLE_FONT);
        sub2.setSpacingAfter(8);
        document.add(sub2);

        PdfPTable infoMatricula = new PdfPTable(2);
        infoMatricula.setWidthPercentage(100);
        infoMatricula.setSpacingAfter(15);

        infoMatricula.addCell(crearCeldaClave("Periodo Académico:"));
        infoMatricula.addCell(crearCeldaValor(matricula.getPeriodo()));

        infoMatricula.addCell(crearCeldaClave("Fecha de Matrícula:"));
        infoMatricula.addCell(crearCeldaValor(matricula.getFecha()));

        document.add(infoMatricula);

        // Tabla de Materias Inscritas
        Paragraph sub3 = new Paragraph("Asignaturas Enroladas", SUBTITLE_FONT);
        sub3.setSpacingAfter(8);
        document.add(sub3);

        PdfPTable tableAsignaturas = new PdfPTable(3);
        tableAsignaturas.setWidthPercentage(100);
        tableAsignaturas.setWidths(new float[]{20f, 60f, 20f});
        tableAsignaturas.setSpacingAfter(15);

        // Cabecera Tabla
        tableAsignaturas.addCell(crearCeldaCabecera("Código"));
        tableAsignaturas.addCell(crearCeldaCabecera("Nombre de Asignatura"));
        tableAsignaturas.addCell(crearCeldaCabecera("Créditos"));

        int totalCreditos = 0;
        for (Asignatura asig : asignaturas) {
            tableAsignaturas.addCell(crearCeldaDatos(asig.getCodigo(), false));
            tableAsignaturas.addCell(crearCeldaDatos(asig.getNombre(), false));
            tableAsignaturas.addCell(crearCeldaDatos(String.valueOf(asig.getCreditos()), false));
            totalCreditos += asig.getCreditos();
        }

        // Fila Total
        tableAsignaturas.addCell(crearCeldaDatos("", true));
        tableAsignaturas.addCell(crearCeldaDatos("TOTAL CRÉDITOS", true));
        tableAsignaturas.addCell(crearCeldaDatos(String.valueOf(totalCreditos), true));

        document.add(tableAsignaturas);

        agregarPieDePagina(document);
        document.close();
    }

    /**
     * Reporte 2: Listado de estudiantes por asignatura.
     */
    public static void generarListadoEstudiantesPorAsignatura(String filePath, Asignatura asignatura, List<Estudiante> estudiantes) throws Exception {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        agregarCabecera(document, "Listado de Estudiantes por Asignatura");

        // Info Asignatura
        PdfPTable infoAsig = new PdfPTable(2);
        infoAsig.setWidthPercentage(100);
        infoAsig.setSpacingAfter(15);

        infoAsig.addCell(crearCeldaClave("Asignatura:"));
        infoAsig.addCell(crearCeldaValor(asignatura.getNombre() + " (" + asignatura.getCodigo() + ")"));

        infoAsig.addCell(crearCeldaClave("Créditos:"));
        infoAsig.addCell(crearCeldaValor(String.valueOf(asignatura.getCreditos())));

        document.add(infoAsig);

        // Tabla de Estudiantes
        Paragraph sub = new Paragraph("Estudiantes Registrados", SUBTITLE_FONT);
        sub.setSpacingAfter(8);
        document.add(sub);

        PdfPTable tableEstudiantes = new PdfPTable(4);
        tableEstudiantes.setWidthPercentage(100);
        tableEstudiantes.setWidths(new float[]{20f, 40f, 25f, 15f});
        tableEstudiantes.setSpacingAfter(15);

        tableEstudiantes.addCell(crearCeldaCabecera("Cédula"));
        tableEstudiantes.addCell(crearCeldaCabecera("Apellidos y Nombres"));
        tableEstudiantes.addCell(crearCeldaCabecera("Email"));
        tableEstudiantes.addCell(crearCeldaCabecera("Teléfono"));

        if (estudiantes.isEmpty()) {
            PdfPCell emptyCell = new PdfPCell(new Paragraph("No hay estudiantes matriculados en esta asignatura.", BODY_FONT));
            emptyCell.setColspan(4);
            emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            emptyCell.setPadding(8);
            tableEstudiantes.addCell(emptyCell);
        } else {
            for (Estudiante est : estudiantes) {
                tableEstudiantes.addCell(crearCeldaDatos(est.getCedula(), false));
                tableEstudiantes.addCell(crearCeldaDatos(est.getApellido() + " " + est.getNombre(), false));
                tableEstudiantes.addCell(crearCeldaDatos(est.getEmail(), false));
                tableEstudiantes.addCell(crearCeldaDatos(est.getTelefono(), false));
            }
        }

        document.add(tableEstudiantes);

        agregarPieDePagina(document);
        document.close();
    }

    /**
     * Reporte 3: Listado de asignaturas por docente.
     */
    public static void generarListadoAsignaturasPorDocente(String filePath, Docente docente, List<Asignatura> asignaturas) throws Exception {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        agregarCabecera(document, "Listado de Asignaturas por Docente");

        // Info Docente
        PdfPTable infoDoc = new PdfPTable(2);
        infoDoc.setWidthPercentage(100);
        infoDoc.setSpacingAfter(15);

        infoDoc.addCell(crearCeldaClave("Docente:"));
        infoDoc.addCell(crearCeldaValor(docente.getApellido() + " " + docente.getNombre()));

        infoDoc.addCell(crearCeldaClave("Cédula:"));
        infoDoc.addCell(crearCeldaValor(docente.getCedula()));

        infoDoc.addCell(crearCeldaClave("Especialidad:"));
        infoDoc.addCell(crearCeldaValor(docente.getEspecialidad()));

        document.add(infoDoc);

        // Tabla de Asignaturas
        Paragraph sub = new Paragraph("Cátedras Asignadas", SUBTITLE_FONT);
        sub.setSpacingAfter(8);
        document.add(sub);

        PdfPTable tableAsig = new PdfPTable(3);
        tableAsig.setWidthPercentage(100);
        tableAsig.setWidths(new float[]{25f, 55f, 20f});
        tableAsig.setSpacingAfter(15);

        tableAsig.addCell(crearCeldaCabecera("Código"));
        tableAsig.addCell(crearCeldaCabecera("Nombre de Asignatura"));
        tableAsig.addCell(crearCeldaCabecera("Créditos"));

        if (asignaturas.isEmpty()) {
            PdfPCell emptyCell = new PdfPCell(new Paragraph("Este docente no tiene asignaturas asignadas.", BODY_FONT));
            emptyCell.setColspan(3);
            emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            emptyCell.setPadding(8);
            tableAsig.addCell(emptyCell);
        } else {
            for (Asignatura asig : asignaturas) {
                tableAsig.addCell(crearCeldaDatos(asig.getCodigo(), false));
                tableAsig.addCell(crearCeldaDatos(asig.getNombre(), false));
                tableAsig.addCell(crearCeldaDatos(String.valueOf(asig.getCreditos()), false));
            }
        }

        document.add(tableAsig);

        agregarPieDePagina(document);
        document.close();
    }

    // Métodos Auxiliares para Celdas PDF
    private static PdfPCell crearCeldaClave(String texto) {
        PdfPCell cell = new PdfPCell(new Paragraph(texto, BOLD_BODY_FONT));
        cell.setBackgroundColor(new Color(245, 247, 250));
        cell.setPadding(6);
        cell.setBorderColor(Color.LIGHT_GRAY);
        return cell;
    }

    private static PdfPCell crearCeldaValor(String texto) {
        PdfPCell cell = new PdfPCell(new Paragraph(texto != null ? texto : "", BODY_FONT));
        cell.setPadding(6);
        cell.setBorderColor(Color.LIGHT_GRAY);
        return cell;
    }

    private static PdfPCell crearCeldaCabecera(String texto) {
        PdfPCell cell = new PdfPCell(new Paragraph(texto, TABLE_HEADER_FONT));
        cell.setBackgroundColor(new Color(28, 54, 88));
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorderColor(Color.DARK_GRAY);
        return cell;
    }

    private static PdfPCell crearCeldaDatos(String texto, boolean esNegrita) {
        PdfPCell cell = new PdfPCell(new Paragraph(texto, esNegrita ? BOLD_BODY_FONT : BODY_FONT));
        cell.setPadding(6);
        cell.setBorderColor(Color.LIGHT_GRAY);
        if (esNegrita) {
            cell.setBackgroundColor(new Color(240, 240, 240));
        }
        return cell;
    }
}
