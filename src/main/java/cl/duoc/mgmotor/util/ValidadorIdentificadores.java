package cl.duoc.mgmotor.util;

import java.util.regex.Pattern;

public class ValidadorIdentificadores {

    private static final Pattern PATRON_UNIDAD = Pattern.compile("^MG-\\d{3}$");
    private static final Pattern PATRON_VIN = Pattern.compile("^[A-HJ-NPR-Z0-9]{17}$");

    public static boolean validarCodigoUnidad(String codigo) {
        return codigo != null && PATRON_UNIDAD.matcher(codigo).matches();
    }

    public static boolean validarVin(String vin) {
        return vin != null && PATRON_VIN.matcher(vin).matches();
    }
}
