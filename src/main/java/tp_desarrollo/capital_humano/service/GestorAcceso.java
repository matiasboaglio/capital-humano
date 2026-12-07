package tp_desarrollo.capital_humano.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tp_desarrollo.capital_humano.domain.Cuestionario;
import tp_desarrollo.capital_humano.dto.CredencialesCandidatoDTO;
import tp_desarrollo.capital_humano.dto.CredencialesConsultorDTO;
import tp_desarrollo.capital_humano.dto.CuestionarioDTO;
import tp_desarrollo.capital_humano.enums.TipoDocumento;
import tp_desarrollo.capital_humano.repository.ConsultorDAO;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GestorAcceso {

    @Autowired
    private final ConsultorDAO consultorDAO;

    @Autowired
    private final GestorCuestionarios gestorCuestionarios;

    // Firma exacta del diagrama: +autenticar(String usuario, String password): bool
    @Transactional(readOnly = true)
    public boolean autenticar(String usuario, String password) {
        if (usuario == null || password == null) {
            return false;
        }

        // Regla especial CU001: usuario en MAYÚSCULAS, máx. 15 caracteres usuario y 20 caracteres clave
        String idNormalizado = usuario.trim().toUpperCase();
        if (idNormalizado.isEmpty() || idNormalizado.length() > 15 || password.isEmpty() || password.length() > 20) {
            return false;
        }

        return consultorDAO.findById(idNormalizado)
                .map(consultor -> consultor.getContrasena().equals(sha(password)))
                .orElse(false);
    }

    // Sobrecarga para el record CredencialesConsultorDTO (Flujo Principal CU001)
    @Transactional(readOnly = true)
    public boolean autenticar(CredencialesConsultorDTO dto) {
        if (dto == null) {
            return false;
        }
        return autenticar(dto.nombreUsuario(), dto.contrasena());
    }

    // Flujo Alternativo 3.A del CU001 (Candidato)
    @Transactional(readOnly = true)
    public Optional<CuestionarioDTO> autenticar(CredencialesCandidatoDTO dto) {
        if (dto == null || dto.tipoDocumento() == null || dto.numeroDocumento() == null || dto.clave() == null) {
            return Optional.empty();
        }

        TipoDocumento tipoDoc;
        try {
            tipoDoc = TipoDocumento.valueOf(dto.tipoDocumento().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

        String nroDoc = dto.numeroDocumento().trim();
        String clave = dto.clave().trim();

        if (nroDoc.isEmpty() || clave.isEmpty()) {
            return Optional.empty();
        }

        // Delega en GestorCuestionarios y verifica que la clave corresponda a ese cuestionario activo/en proceso
        return gestorCuestionarios.buscarActivoOEnProceso(tipoDoc, nroDoc)
                .filter(c -> c.claveCuestionario() != null && c.claveCuestionario().equals(clave));
    }

    // Firma exacta del diagrama: +bloquear(Cuestionario q): void
    @Transactional
    public void bloquear(Cuestionario q) {
        if (q != null) {
            q.getEstado().expirar(q);
            gestorCuestionarios.guardar(gestorCuestionarios.toDTO(q));
        }
    }

    // Firma exacta del diagrama: +sha(String s): String
    public String sha(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al generar hash SHA-256", e);
        }
    }
}