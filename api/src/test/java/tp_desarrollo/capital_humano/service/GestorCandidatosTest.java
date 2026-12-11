package tp_desarrollo.capital_humano.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.enums.*;
import tp_desarrollo.capital_humano.repository.CandidatoDAO;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorCandidatosTest {

    @Mock CandidatoDAO dao;
    @InjectMocks GestorCandidatos gestor;
    
    private static final String CAB="Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado\n";
    
    private String fila(String nro,String eliminado){
        return nro 
            +";PEREZ;ANA;123;DNI;2000-01-01;M;ARGENTINA;ana@example.invalid;TERCIARIO;"
            +eliminado+"\n";
    }
    
    @Test void importaCreaActualizaElimina(){
        var c = new Candidato();
        var d = new Candidato();
        
        when(dao.findByNroCandidato("N1")).thenReturn(Optional.empty());
        when(dao.findByNroCandidato("N2")).thenReturn(Optional.of(c));
        when(dao.findByNroCandidato("N3")).thenReturn(Optional.of(d));

        var r=gestor.importar(CAB+fila("N1","False")
            + fila("N2","False")+fila("N3","True"));
        
        assertEquals(1,r.cantidadCreados());
        assertEquals(1,r.cantidadActualizados());
        assertEquals(1,r.cantidadEliminados());
        assertTrue(d.isEliminado());
        assertEquals("ANA",c.getNombre());
        verify(dao,times(3)).save(any());
    }
    
    @Test void validaFormato(){
        assertThrows(IllegalArgumentException.class,()->gestor.importar(""));
        assertThrows(IllegalArgumentException.class,()->gestor.importar("a;b"));
        assertThrows(IllegalArgumentException.class,()->gestor.importar(CAB.replace("Apellido","otro")));
        assertThrows(IllegalArgumentException.class,()->gestor.importar(CAB+"X;Y"));
        assertThrows(IllegalArgumentException.class,()->gestor.importar(CAB+fila("N1","no")));
        assertThrows(IllegalArgumentException.class,()->gestor.importar(CAB+fila("N1","False").replace(";M;",";X;")));
        assertThrows(IllegalArgumentException.class,()->gestor.importar(CAB+fila("N1","False").replace("ana@example.invalid","mal")));
        assertThrows(IllegalArgumentException.class,()->gestor.importar(CAB+fila("N1","False").replace("2000-01-01","2999-01-01")));
    }
    
    @Test void rechazaDuplicado(){
        assertThrows(IllegalArgumentException.class,()->gestor.importar(CAB+fila("N1","False")+fila("N1","False")));
    }
    
    @Test void parserComillas(){
        assertEquals(List.of(List.of("a;b","c\"d"),List.of("e","f")),GestorCandidatos.leerCSV("\"a;b\";\"c\"\"d\"\r\ne;f"));
        assertThrows(IllegalArgumentException.class,()->GestorCandidatos.leerCSV("\"x"));
        assertThrows(IllegalArgumentException.class,()->GestorCandidatos.leerCSV(null));
    }
    
    @Test void buscaConvierte(){

        var c = new Candidato();
        c.setIdCandidato("CA1");
        c.setNroCandidato("N1");
        c.setNombre("ANA");
        c.setApellido("PEREZ");
        c.setTipoDocumento(TipoDocumento.DNI);
        c.setNumeroDocumento("123");

        when(dao.findByidCandidatoAndEliminadoFalse("CA1"))
            .thenReturn(Optional.of(c));
        
        when(dao.findByEliminadoFalse())
            .thenReturn(List.of(c));
            
        assertEquals("N1",gestor.buscarPorId("CA1").nroCandidato());
        assertEquals(1,gestor.buscarCandidatos(new CandidatoNombreApellidoNroCandidatoDTO("ana","per","n1")).size());
        assertEquals(0,gestor.buscarCandidatos(new CandidatoNombreApellidoNroCandidatoDTO("otro",null,null)).size());
        assertEquals(0,gestor.buscarCandidatos(new CandidatoNombreApellidoNroCandidatoDTO(null,"otro",null)).size());
        assertEquals(0,gestor.buscarCandidatos(new CandidatoNombreApellidoNroCandidatoDTO(null,null,"otro")).size());
        
        var q = new Cuestionario();
        q.setClaveCuestionario("ABC12345");

        assertEquals("ABC12345",gestor.toCandidatoClaveDTO(c,q).claveIngreso());
        assertThrows(IllegalArgumentException.class,()->gestor.buscarEntidad("X"));
    }
}
