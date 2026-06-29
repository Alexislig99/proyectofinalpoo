package proyectofinal.model;

public class Estudiante extends Persona {
    private String fechaNacimiento;

    public Estudiante(String cedula, String nombre, String apellido, String email, String telefono, String fechaNacimiento) {
        super(cedula, nombre, apellido, email, telefono);
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(String fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    @Override
    public String getDetalles() {
        return "Estudiante: " + getNombre() + " " + getApellido() + ", Fecha de Nacimiento: " + fechaNacimiento;
    }
}
