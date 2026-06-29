package proyectofinal.util;

import java.util.regex.Pattern;
import proyectofinal.exceptions.ValidationException;

public class DataValidator {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    /**
     * Valida que un campo de texto no sea nulo ni vacío.
     */
    public static void validarNoVacio(String valor, String nombreCampo) throws ValidationException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidationException("El campo '" + nombreCampo + "' no puede estar vacío.");
        }
    }

    /**
     * Valida el formato de un correo electrónico.
     */
    public static void validarEmail(String email) throws ValidationException {
        validarNoVacio(email, "Correo Electrónico");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("El formato del correo electrónico '" + email + "' no es válido.");
        }
    }

    /**
     * Valida que una cadena sea un número positivo.
     */
    public static int validarEntero(String valor, String nombreCampo) throws ValidationException {
        validarNoVacio(valor, nombreCampo);
        try {
            int num = Integer.parseInt(valor.trim());
            if (num <= 0) {
                throw new ValidationException("El campo '" + nombreCampo + "' debe ser un número entero positivo mayor a cero.");
            }
            return num;
        } catch (NumberFormatException e) {
            throw new ValidationException("El campo '" + nombreCampo + "' debe ser un valor numérico entero.");
        }
    }

    /**
     * Valida una cédula de identidad ecuatoriana utilizando el algoritmo de módulo 10.
     */
    public static void validarCedulaEcuatoriana(String cedula) throws ValidationException {
        validarNoVacio(cedula, "Cédula");
        cedula = cedula.trim();

        if (cedula.length() != 10) {
            throw new ValidationException("La cédula debe tener exactamente 10 dígitos numéricos.");
        }

        try {
            // Verificar que todos sean dígitos
            Long.parseLong(cedula);
        } catch (NumberFormatException e) {
            throw new ValidationException("La cédula debe contener únicamente dígitos numéricos.");
        }

        // Obtener provincia (primeros dos dígitos)
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (provincia < 1 || (provincia > 24 && provincia != 30)) {
            throw new ValidationException("Los dos primeros dígitos de la cédula no corresponden a una provincia válida.");
        }

        // Tercer dígito debe ser menor a 6
        int tercerDigito = Character.getNumericValue(cedula.charAt(2));
        if (tercerDigito >= 6) {
            throw new ValidationException("El tercer dígito de la cédula no es válido para personas naturales.");
        }

        // Algoritmo de verificación módulo 10 (Algoritmo de Luhn adaptado)
        int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};
        int suma = 0;

        for (int i = 0; i < 9; i++) {
            int digito = Character.getNumericValue(cedula.charAt(i));
            int producto = digito * coeficientes[i];
            if (producto >= 10) {
                producto -= 9;
            }
            suma += producto;
        }

        int digitoVerificadorCalculado = (suma % 10 == 0) ? 0 : 10 - (suma % 10);
        int digitoVerificadorReal = Character.getNumericValue(cedula.charAt(9));

        if (digitoVerificadorCalculado != digitoVerificadorReal) {
            throw new ValidationException("La cédula ingresada no es válida (falló el dígito verificador).");
        }
    }
}
