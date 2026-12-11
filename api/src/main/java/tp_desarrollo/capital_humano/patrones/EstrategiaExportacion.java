package tp_desarrollo.capital_humano.patrones;

import java.util.List;

public interface EstrategiaExportacion {
    void exportar(List<String> encabezados, List<String[]> filas, String ruta);
    boolean admiteFormato(String formato);
    String obtenerTipoMime(String formato);
}