package proyectofinal.model;

public class Asignatura {
    private String codigo;
    private String nombre;
    private int creditos;
    private String docenteCedula; // Cédula del docente asignado, puede ser nula

    public Asignatura(String codigo, String nombre, int creditos, String docenteCedula) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.creditos = creditos;
        this.docenteCedula = docenteCedula;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public String getDocenteCedula() {
        return docenteCedula;
    }

    public void setDocenteCedula(String docenteCedula) {
        this.docenteCedula = docenteCedula;
    }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}
