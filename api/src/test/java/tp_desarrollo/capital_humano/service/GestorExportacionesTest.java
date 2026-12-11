package tp_desarrollo.capital_humano.service;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.enums.*;
import tp_desarrollo.capital_humano.patrones.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorExportacionesTest {
    @Mock GestorCuestionarios cuestionarios;
    private GestorExportaciones gestor() {
        return new GestorExportaciones(cuestionarios, List.of(new ExportacionCSV(), new ExportacionExcel()));
    }

    private void datos() {
        when(cuestionarios.datosEvaluacion("EV1")).thenReturn(new EvaluacionResultadoDTO("EV1", "PUESTO A", List.of(new CandidatoClaveDTO("CA1", "PEREZ", "ANA", TipoDocumento.DNI, "123", "ABC12345"))));
    }

    @Test
    void csv() {
        datos();
        var a = gestor().exportar("EV1", "CSV");
        assertTrue(a.nombre().endsWith("-PUESTO_A.csv"));
        assertEquals("text/csv", a.tipo());
        assertTrue(new String(a.contenido(), java.nio.charset.StandardCharsets.UTF_8).contains("ABC12345"));
    }

    @Test
    void xlsx() {
        datos();
        var a = gestor().exportar("EV1", "xlsx");
        assertTrue(a.nombre().endsWith(".xlsx"));
        assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", a.tipo());
        assertTrue(a.contenido().length>0);
    }

    @Test
    void xls() {
        datos();
        var a = gestor().exportar("EV1", "xls");
        assertEquals("application/vnd.ms-excel", a.tipo());
        assertTrue(a.contenido().length>0);
    }

    @Test
    void formatoInvalido() {
        datos();
        assertThrows(IllegalArgumentException.class, () -> gestor().exportar("EV1", "pdf"));
    }

}
