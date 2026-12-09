package tp_desarrollo.capital_humano.patrones;

import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import org.springframework.stereotype.Component;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@Component
public class ExportacionExcel implements EstrategiaExportacion {

    @Override
    public void exportar(List<String> encabezados, List<String[]> filas, String ruta) {
        try (OutputStream os = new FileOutputStream(ruta);
             Workbook wb = new Workbook(os, "CapitalHumano", "1.0")) {
            Worksheet ws = wb.newWorksheet("Datos");

            for (int c = 0; c < encabezados.size(); c++) {
                ws.value(0, c, encabezados.get(c));
            }
            for (int r = 0; r < filas.size(); r++) {
                for (int c = 0; c < filas.get(r).length; c++) {
                    ws.value(r + 1, c, filas.get(r)[c]);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al exportar Excel", e);
        }
    }
}