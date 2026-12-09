package tp_desarrollo.capital_humano.service;

import java.math.BigDecimal;
import java.util.Locale;

public final class Validaciones {

    private Validaciones() {}
    
    public static String texto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank())
            throw new IllegalArgumentException(campo + " es obligatorio");
        if (valor.trim().length() > maximo)
            throw new IllegalArgumentException(campo + " supera " + maximo + " caracteres");
        
        return valor.trim().toUpperCase(Locale.ROOT);
    }
    public static boolean contiene(String valor, String filtro) {
        return filtro == null 
            || filtro.isBlank()
            || (valor != null && valor.toUpperCase(Locale.ROOT).contains(filtro.trim().toUpperCase(Locale.ROOT)));
    }
    public static BigDecimal ponderacion(BigDecimal valor) {
        if (valor == null || valor.signum() < 0 || valor.compareTo(BigDecimal.TEN) > 0)
            throw new IllegalArgumentException("La ponderación debe estar entre 0 y 10");
        
        return valor;
    }
    public static String opcional(String valor, int maximo) {
        if (valor == null || valor.isBlank()) return "";
        return texto(valor, "Descripción", maximo);
    }

    /** Recibe pares nombre/valor para informar todas las omisiones en un único mensaje. */
    public static void requeridos(String... pares) {
        java.util.List<String> faltantes = new java.util.ArrayList<>();

        for (int i = 0; i < pares.length; i += 2) 
            if (pares[i+1] == null || pares[i+1].isBlank())
                faltantes.add(pares[i]);
        
        if (!faltantes.isEmpty())
            throw new IllegalArgumentException("Complete los campos: " + String.join(", ", faltantes));
    }
}
