package tp_desarrollo.capital_humano.patrones;

import org.springframework.stereotype.Component;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class ExportacionCSV implements EstrategiaExportacion {

    private static final String SEPARADOR = ";";

    @Override
    public void exportar(List<String> encabezados, List<String[]> filas, String ruta) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ruta, StandardCharsets.UTF_8))) {
            if (encabezados != null && !encabezados.isEmpty()) {
                writer.write(encabezados.stream().map(this::celda).collect(java.util.stream.Collectors.joining(SEPARADOR)));
                writer.newLine();
            }
            if (filas != null) {
                for (String[] fila : filas) {
                    writer.write(java.util.Arrays.stream(fila).map(this::celda).collect(java.util.stream.Collectors.joining(SEPARADOR)));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al exportar el archivo CSV en: " + ruta, e);
        }
    }

    private String celda(String s) {
        if (s == null) return "";
        if (s.matches("^[=+@\\-].*")) s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    @Override
    public boolean admiteFormato(String formato) {
        return "csv".equalsIgnoreCase(formato);
    }

    @Override
    public String obtenerTipoMime(String formato) {
        return "text/csv";
    }
}
