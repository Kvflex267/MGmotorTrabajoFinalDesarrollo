package cl.duoc.mgmotor.model;

import cl.duoc.mgmotor.exception.RutInvalidoException;
import java.util.regex.Pattern;

public class ClienteMG {

    private String rut;
    private String nombre;
    private String correo;
    private String telefono;

    public ClienteMG(String rut, String nombre, String correo, String telefono)
            throws RutInvalidoException {
        if (!validarFormatoRut(rut)) {
            throw new RutInvalidoException("El RUT ingresado no cumple con el formato estándar chileno.");
        }
        this.rut = rut;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
    }

    private boolean validarFormatoRut(String rut) {
        return rut != null && Pattern.matches("^\\d{7,8}-[0-9kK]{1}$", rut);
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
}
