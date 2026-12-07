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
                writer.write(String.join(SEPARADOR, encabezados));
                writer.newLine();
            }
            if (filas != null) {
                for (String[] fila : filas) {
                    writer.write(String.join(SEPARADOR, fila));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al exportar el archivo CSV en: " + ruta, e);
        }
    }
}