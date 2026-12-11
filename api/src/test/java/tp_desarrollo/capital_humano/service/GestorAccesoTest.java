package tp_desarrollo.capital_humano.service;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.repository.*;
import tp_desarrollo.capital_humano.enums.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorAccesoTest {
    @Mock ConsultorDAO dao;
    @Mock GestorCuestionarios cuestionarios;
    @InjectMocks GestorAcceso gestor;

    @Test
    void credencialesInvalidas() {
        assertFalse(gestor.autenticar(null, "x"));
        assertFalse(gestor.autenticar("A", null));
        assertFalse(gestor.autenticar(" ", "x"));
        assertFalse(gestor.autenticar("A!", "x"));
        assertFalse(gestor.autenticar("A", ""));
        assertFalse(gestor.autenticar("A".repeat(16), "x"));
        assertFalse(gestor.autenticar("A", "x".repeat(21)));
        verifyNoInteractions(dao);
    }

    @Test
    void consultorInexistente() {
        assertFalse(gestor.autenticar(" demo ", "clave"));
        verify(dao).findById("DEMO");
        assertThrows(IllegalArgumentException.class, () -> gestor.buscarConsultor("DEMO"));
    }

    @Test
    void claveLocalValidaEIncorrecta() throws Exception {
        byte[] salt = new byte[16];
        var spec = new javax.crypto.spec.PBEKeySpec("clave".toCharArray(), salt, 100000, 256);
        byte[] hash = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        spec.clearPassword();
        var c = new Consultor();
        c.setContrasena("pbkdf2$100000$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(hash));
        when(dao.findById("DEMO")).thenReturn(Optional.of(c));
        assertTrue(gestor.autenticar(new CredencialesConsultorDTO(" demo ", "clave")));
        assertFalse(gestor.autenticar("DEMO", "otra"));
        assertSame(c, gestor.buscarConsultor("DEMO"));
    }

    @Test
    void hashInvalido() {
        var c = new Consultor();
        when(dao.findById("DEMO")).thenReturn(Optional.of(c));
        assertFalse(gestor.autenticar("DEMO", "x"));
        c.setContrasena("pbkdf2$1$a$b");
        assertFalse(gestor.autenticar("DEMO", "x"));
        c.setContrasena("pbkdf2$mal");
        assertFalse(gestor.autenticar("DEMO", "x"));
    }

    @Test
    void candidatoValido() {
        when(cuestionarios.autenticar(TipoDocumento.DNI, "123", "ABC12345")).thenReturn(Optional.of("CU1"));
        assertEquals(Optional.of("CU1"), gestor.autenticar(new CredencialesCandidatoDTO(" dni ", " 123 ", "ABC12345")));
    }

    @Test
    void candidatoInvalido() {
        assertTrue(gestor.autenticar((CredencialesCandidatoDTO)null).isEmpty());
        assertTrue(gestor.autenticar(new CredencialesCandidatoDTO("OTRO_INVALIDO", "123", "ABC12345")).isEmpty());
        assertTrue(gestor.autenticar(new CredencialesCandidatoDTO("DNI", " ", "ABC12345")).isEmpty());
        assertTrue(gestor.autenticar(new CredencialesCandidatoDTO("DNI", "123", "123")).isEmpty());
        verifyNoInteractions(cuestionarios);
    }

    @Test
    void shaConocido() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", gestor.sha("abc"));
    }

}
