package cl.duoc.mgmotor.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Formato {

    private static final NumberFormat CLP = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    static {
        CLP.setMinimumFractionDigits(0);
        CLP.setMaximumFractionDigits(0);
    }

    private Formato() {}

    public static String clp(double monto) {
        return CLP.format(Math.round(monto));
    }
}
