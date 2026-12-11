package tp_desarrollo.capital_humano.patrones;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tp_desarrollo.capital_humano.enums.TipoModificacion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObservableTest {

    @Mock Observer observador1;
    @Mock Observer observador2;
    @Mock Observer observador3;

    private Observable observable;

    @BeforeEach
    void preparar(){
        observable = new Observable(){};
    }

    private EventoAuditoria evento(){
        return new EventoAuditoria(
            "PREGUNTA",
            "PR001",
            TipoModificacion.ELIMINACION,
            "PREGUNTA DE PRUEBA",
            "CONSULTOR",
            LocalDateTime.now()
        );
    }

    @Test
    void registraYNotificaObservador(){
        EventoAuditoria e = evento();

        observable.addObserver(observador1);
        observable.notifyObservers(e);

        verify(observador1).update(e);
    }

    @Test
    void notificaMultiplesObservadores(){
        EventoAuditoria e = evento();

        observable.addObserver(observador1);
        observable.addObserver(observador2);
        observable.addObserver(observador3);

        observable.notifyObservers(e);

        verify(observador1).update(e);
        verify(observador2).update(e);
        verify(observador3).update(e);
    }

    @Test
    void noRegistraObservadoresDuplicados(){
        EventoAuditoria e = evento();

        observable.addObserver(observador1);
        observable.addObserver(observador1);
        observable.addObserver(observador1);

        observable.notifyObservers(e);

        verify(observador1,times(1)).update(e);
    }

    @Test
    void eliminaObservadorRegistrado(){
        EventoAuditoria e = evento();

        observable.addObserver(observador1);
        observable.addObserver(observador2);

        assertTrue(observable.removeObserver(observador1));

        observable.notifyObservers(e);

        verifyNoInteractions(observador1);
        verify(observador2).update(e);
    }

    @Test
    void noEliminaObservadorInexistente(){
        assertFalse(observable.removeObserver(observador1));
    }

    @Test
    void rechazaObservadorNulo(){
        assertThrows(NullPointerException.class,
            ()->observable.addObserver(null));
    }

    @Test
    void permiteNotificarSinObservadores(){
        assertDoesNotThrow(
            ()->observable.notifyObservers(evento()));
    }

    @Test
    void propagaExcepcionDelObservador(){
        EventoAuditoria e = evento();

        observable.addObserver(observador1);

        doThrow(new IllegalStateException("Error de auditoría"))
            .when(observador1).update(e);

        assertThrows(IllegalStateException.class,
            ()->observable.notifyObservers(e));
    }
}