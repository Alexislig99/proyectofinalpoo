package proyectofinal.factory;

import proyectofinal.model.Docente;
import proyectofinal.model.Estudiante;
import proyectofinal.model.Persona;

public class PersonaFactory {
    
    /**
     * Fábrica para crear objetos que heredan de Persona.
     * 
     * @param tipo "estudiante" o "docente"
     * @param cedula Cédula del usuario
     * @param nombre Nombre del usuario
     * @param apellido Apellido del usuario
     * @param email Correo electrónico
     * @param telefono Teléfono de contacto
     * @param extra Atributo adicional (fecha de nacimiento para estudiante, especialidad para docente)
     * @return Persona instanciada (Estudiante o Docente)
     */
    public static Persona crearPersona(String tipo, String cedula, String nombre, String apellido, 
                                       String email, String telefono, String extra) {
        if (tipo == null) {
            return null;
        }
        
        if (tipo.equalsIgnoreCase("estudiante")) {
            return new Estudiante(cedula, nombre, apellido, email, telefono, extra);
        } else if (tipo.equalsIgnoreCase("docente")) {
            return new Docente(cedula, nombre, apellido, email, telefono, extra);
        }
        
        throw new IllegalArgumentException("Tipo de persona no soportado por la fábrica: " + tipo);
    }
}
