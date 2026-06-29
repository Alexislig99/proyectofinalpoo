package proyectofinal.model;

import java.util.List;

public class Matricula {
    private String id; // ID único en MongoDB
    private String estudianteCedula;
    private String periodo;
    private String fecha;
    private List<String> asignaturasCodigos;

    public Matricula(String id, String estudianteCedula, String periodo, String fecha, List<String> asignaturasCodigos) {
        this.id = id;
        this.estudianteCedula = estudianteCedula;
        this.periodo = periodo;
        this.fecha = fecha;
        this.asignaturasCodigos = asignaturasCodigos;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEstudianteCedula() {
        return estudianteCedula;
    }

    public void setEstudianteCedula(String estudianteCedula) {
        this.estudianteCedula = estudianteCedula;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public List<String> getAsignaturasCodigos() {
        return asignaturasCodigos;
    }

    public void setAsignaturasCodigos(List<String> asignaturasCodigos) {
        this.asignaturasCodigos = asignaturasCodigos;
    }
}
