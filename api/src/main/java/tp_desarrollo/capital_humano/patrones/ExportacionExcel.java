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
        if (ruta.toLowerCase(java.util.Locale.ROOT).endsWith(".xls")) {
            exportarXls(encabezados, filas, ruta);
            return;
        }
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

    private void exportarXls(List<String> encabezados, List<String[]> filas, String ruta) {
        if (filas.size() > 65535) throw new IllegalArgumentException("El formato XLS admite hasta 65535 filas de datos; seleccione XLSX o CSV");
        try (var wb = new org.apache.poi.hssf.usermodel.HSSFWorkbook(); var os = new FileOutputStream(ruta)) {
            var hoja = wb.createSheet("Datos");
            var cabecera = hoja.createRow(0);
            for (int c = 0; c < encabezados.size(); c++) cabecera.createCell(c).setCellValue(encabezados.get(c));
            for (int i = 0; i < filas.size(); i++) {
                var fila = hoja.createRow(i + 1);
                for (int j = 0; j < filas.get(i).length; j++) fila.createCell(j).setCellValue(filas.get(i)[j]);
            }
            wb.write(os);
        } catch (IOException e) { throw new IllegalStateException("Error al exportar XLS", e); }
    }

    @Override
    public boolean admiteFormato(String formato) {
        return "xls".equalsIgnoreCase(formato)
            || "xlsx".equalsIgnoreCase(formato);
    }

    @Override
    public String obtenerTipoMime(String formato) {
        return "xls".equalsIgnoreCase(formato)
                ? "application/vnd.ms-excel"
                : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }
}
