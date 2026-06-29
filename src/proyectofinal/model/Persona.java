package proyectofinal.model;

public abstract class Persona {
    private String cedula;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;

    public Persona(String cedula, String nombre, String apellido, String email, String telefono) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.telefono = telefono;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // Método abstracto para demostrar polimorfismo
    public abstract String getDetalles();

    @Override
    public String toString() {
        return nombre + " " + apellido + " (" + cedula + ")";
    }
}
