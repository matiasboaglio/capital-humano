package tp_desarrollo.capital_humano;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.time.LocalDate;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.repository.FuncionDAO;
import tp_desarrollo.capital_humano.service.GestorFunciones;


@ExtendWith(MockitoExtension.class)
class GestorFuncionesTest {
    @Mock FuncionDAO dao;
    @InjectMocks
    GestorFunciones gestor;
    private FuncionDTO datos() {
        return new FuncionDTO(null,"analista","empresa",LocalDate.now(),"perfil",List.of(),false,"P1");
    }

    private Funcion funcion() {
        Funcion f = new Funcion();

        f.setIdFuncion("FU001");
        f.setCodigo("P1");
        f.setNombre("ANALISTA");
        f.setEmpresa("EMPRESA");
        f.setDescripcion("PERFIL");

        return f;
    }
}
