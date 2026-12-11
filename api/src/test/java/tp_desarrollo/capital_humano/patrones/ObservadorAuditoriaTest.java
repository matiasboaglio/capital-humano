package tp_desarrollo.capital_humano.patrones;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tp_desarrollo.capital_humano.domain.Consultor;
import tp_desarrollo.capital_humano.domain.RegistroAuditoria;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import tp_desarrollo.capital_humano.repository.RegistroAuditoriaDAO;
import tp_desarrollo.capital_humano.service.GestorAcceso;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObservadorAuditoriaTest {

    @Mock RegistroAuditoriaDAO dao;
    @Mock GestorAcceso gestorAcceso;

    @InjectMocks ObservadorAuditoria observador;

    private EventoAuditoria evento(String consultor){
        return new EventoAuditoria(
            "PREGUNTA",
            "PR001",
            TipoModificacion.ELIMINACION,
            "PREGUNTA DE PRUEBA",
            consultor,
            LocalDateTime.of(2026,12,11,10,30)
        );
    }

    @Test
    void registraAuditoriaCorrectamente(){
        Consultor c = new Consultor();
        EventoAuditoria e = evento("CONSULTOR");

        when(gestorAcceso.buscarConsultor("CONSULTOR"))
            .thenReturn(c);

        observador.update(e);

        ArgumentCaptor<RegistroAuditoria> captor =
            ArgumentCaptor.forClass(RegistroAuditoria.class);

        verify(dao).save(captor.capture());

        RegistroAuditoria registro = captor.getValue();

        assertEquals("PR001",registro.getIdEntidadAfectada());
        assertEquals("PREGUNTA: PREGUNTA DE PRUEBA",
            registro.getNombreEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION,
            registro.getDescripcion());
        assertEquals(e.fechaHora(),registro.getFechaHora());
        assertSame(c,registro.getConsultor());
    }

    @Test
    void rechazaEventoNulo(){
        assertThrows(IllegalArgumentException.class,
            ()->observador.update(null));

        verifyNoInteractions(dao,gestorAcceso);
    }

    @Test
    void rechazaEventoSinConsultor(){
        assertThrows(IllegalArgumentException.class,
            ()->observador.update(evento(null)));

        verifyNoInteractions(dao,gestorAcceso);
    }

    @Test
    void rechazaEventoConConsultorVacio(){
        assertThrows(IllegalArgumentException.class,
            ()->observador.update(evento(" ")));

        verifyNoInteractions(dao,gestorAcceso);
    }

    @Test
    void normalizaIdentificadorConsultor(){
        Consultor c = new Consultor();

        when(gestorAcceso.buscarConsultor("CONSULTOR"))
            .thenReturn(c);

        observador.update(evento(" consultor "));

        verify(gestorAcceso).buscarConsultor("CONSULTOR");
        verify(dao).save(any(RegistroAuditoria.class));
    }

    @Test
    void asignaFechaHoraCuandoNoSeInforma(){
        Consultor c = new Consultor();

        when(gestorAcceso.buscarConsultor("CONSULTOR"))
            .thenReturn(c);

        EventoAuditoria e = new EventoAuditoria(
            "PREGUNTA",
            "PR001",
            TipoModificacion.ELIMINACION,
            "PREGUNTA DE PRUEBA",
            "CONSULTOR",
            null
        );

        LocalDateTime antes = LocalDateTime.now();

        observador.update(e);

        LocalDateTime despues = LocalDateTime.now();

        ArgumentCaptor<RegistroAuditoria> captor =
            ArgumentCaptor.forClass(RegistroAuditoria.class);

        verify(dao).save(captor.capture());

        LocalDateTime fechaHora = captor.getValue().getFechaHora();

        assertNotNull(fechaHora);
        assertFalse(fechaHora.isBefore(antes));
        assertFalse(fechaHora.isAfter(despues));
    }

    @Test
    void propagaErrorDePersistencia(){
        Consultor c = new Consultor();

        when(gestorAcceso.buscarConsultor("CONSULTOR"))
            .thenReturn(c);

        when(dao.save(any(RegistroAuditoria.class)))
            .thenThrow(new IllegalStateException(
                "Error de persistencia"));

        assertThrows(IllegalStateException.class,
            ()->observador.update(evento("CONSULTOR")));
    }
}
