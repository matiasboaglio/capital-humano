package tp_desarrollo.capital_humano;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.math.BigDecimal;
import tp_desarrollo.capital_humano.domain.OpcionRespuesta;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.repository.OpcionRespuestaDAO;
import tp_desarrollo.capital_humano.service.GestorOpciones;


@ExtendWith(MockitoExtension.class)
class GestorOpcionesTest {
    @Mock OpcionRespuestaDAO dao;
    @InjectMocks
    GestorOpciones gestor;

    private OpcionRespuestaDTO dto(String id) {
        return new OpcionRespuestaDTO(id,"BINARIA","SI",BigDecimal.TEN,1);
    }

    private OpcionRespuesta opcion() {
        var o=gestor.toEntity(dto(null));

        o.setIdOpcionRespuesta("OP1");
        o.setDescripcionGrupo("BINARIA");

        return o;
    }

    private OpcionRespuestaGrupoDTO grupo(Integer a,Integer b,String x,String y) {
        return new OpcionRespuestaGrupoDTO("binaria","opciones",List.of(new OpcionRespuestaOrdenDescripcionDTO(a,x),new OpcionRespuestaOrdenDescripcionDTO(b,y)));
    }
}
