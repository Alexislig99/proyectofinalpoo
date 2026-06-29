package proyectofinal.model;

public class Docente extends Persona {
    private String especialidad;

    public Docente(String cedula, String nombre, String apellido, String email, String telefono, String especialidad) {
        super(cedula, nombre, apellido, email, telefono);
        this.especialidad = especialidad;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    @Override
    public String getDetalles() {
        return "Docente: " + getNombre() + " " + getApellido() + ", Especialidad: " + especialidad;
    }
}
