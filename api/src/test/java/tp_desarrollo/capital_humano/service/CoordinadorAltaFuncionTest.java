package tp_desarrollo.capital_humano.service;

import java.util.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CoordinadorAltaFuncionTest {
    @Mock GestorFunciones funciones;
    @Mock GestorCompetencias competencias;
    @InjectMocks CoordinadorAltaFuncion gestor;
    private FuncionDTO dto(List<FuncionCompetenciaDTO> lista) {
        return new FuncionDTO(null, "ANALISTA", "EMP", null, "DESC", lista, false, "COD");
    }

    @Test
    void altaAsociaCompetencia() {
        var fc = new FuncionCompetenciaDTO(null, "CO1", BigDecimal.TEN);
        var d = dto(List.of(fc));
        var f = new Funcion();
        f.setIdFuncion("FU1");
        when(funciones.guardar(d)).thenReturn(f);
        when(funciones.toDTO(f)).thenReturn(d);
        assertSame(d, gestor.alta(d));
        verify(competencias).buscarPorId("CO1");
        verify(competencias).guardaFuncionCompetencia(new FuncionCompetenciaDTO("FU1", "CO1", BigDecimal.TEN));
    }

    @Test
    void rechazaSinCompetencias() {
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(dto(List.of())));
        verifyNoInteractions(funciones);
    }

    @Test
    void rechazaCompetenciasDuplicadas() {
        var fc = new FuncionCompetenciaDTO(null, "CO1", BigDecimal.TEN);
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(dto(List.of(fc, fc))));
        verifyNoInteractions(funciones);
    }

    @Test
    void rechazaPonderacionInvalida() {
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(dto(List.of(new FuncionCompetenciaDTO(null, "CO1", BigDecimal.valueOf(11))))));
        verifyNoInteractions(funciones, competencias);
    }

}
