package tp_desarrollo.capital_humano.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.enums.TipoDocumento;
import tp_desarrollo.capital_humano.repository.ConsultorDAO;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import javax.naming.Context;
import javax.naming.directory.InitialDirContext;

@Service @RequiredArgsConstructor
public class GestorAcceso {

    private final ConsultorDAO consultorDAO;
    private final GestorCuestionarios gestorCuestionarios;
    
    @Value("${app.ldap.url:}") private String ldapUrl = "";
    @Value("${app.ldap.dn:}") private String ldapDn = "";
    @Transactional(readOnly = true)
    public boolean autenticar(String usuario, String password) {
        if (usuario == null || password == null) return false;
        String id = usuario.trim().toUpperCase(Locale.ROOT);
        if (id.isEmpty() || id.length() > 15 || password.isEmpty() || password.length() > 20 || !id.matches("[A-Z0-9._-]+")) return false;
        var consultor = consultorDAO.findById(id);
        if (consultor.isEmpty()) return false;
        if (!ldapUrl.isBlank()) return autenticarLDAP(id, password);
        return verificarLocal(consultor.get().getContrasena(), password);
    }

    @Transactional(readOnly = true)
    public boolean autenticar(CredencialesConsultorDTO dto) { 
        return dto != null && autenticar(dto.nombreUsuario(), dto.contrasena()); 
    }
    
    private boolean autenticarLDAP(String usuario, String clave) {
        if (!ldapUrl.startsWith("ldaps://") || ldapDn.isBlank()) return false;
        Hashtable<String,String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory"); env.put(Context.PROVIDER_URL, ldapUrl);
        env.put(Context.SECURITY_AUTHENTICATION, "simple"); env.put(Context.SECURITY_PRINCIPAL, ldapDn.replace("{usuario}", usuario)); env.put(Context.SECURITY_CREDENTIALS, clave);
        env.put("com.sun.jndi.ldap.connect.timeout", "5000"); env.put("com.sun.jndi.ldap.read.timeout", "5000");
        try { var ctx = new InitialDirContext(env); ctx.close(); return true; } catch (javax.naming.NamingException e) { return false; }
    }

    @Transactional(noRollbackFor = IllegalStateException.class)
    public Optional<String> autenticar(CredencialesCandidatoDTO dto) {
        if (dto == null || dto.tipoDocumento() == null || dto.numeroDocumento() == null || dto.clave() == null) return Optional.empty();
        TipoDocumento tipo;
        try { tipo = TipoDocumento.valueOf(dto.tipoDocumento().trim().toUpperCase(Locale.ROOT)); } catch (IllegalArgumentException e) { return Optional.empty(); }
        if (dto.numeroDocumento().isBlank() || !dto.clave().matches("[A-Za-z0-9]{8}")) return Optional.empty();
        return gestorCuestionarios.autenticar(tipo, dto.numeroDocumento().trim(), dto.clave().trim());
    }

    public String sha(String s) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private boolean verificarLocal(String almacenada, String clave) {
        if (almacenada == null || !almacenada.startsWith("pbkdf2$")) return false;
        try {
            String[] partes = almacenada.split("\\$", -1);
            int iteraciones = Integer.parseInt(partes[1]);
            if (iteraciones < 100000 || iteraciones > 1000000) return false;
            var spec = new javax.crypto.spec.PBEKeySpec(clave.toCharArray(), Base64.getDecoder().decode(partes[2]), iteraciones, 256);
            try {
                byte[] calculada = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
                return MessageDigest.isEqual(calculada, Base64.getDecoder().decode(partes[3]));
            } finally { spec.clearPassword(); }
        } catch (RuntimeException | java.security.GeneralSecurityException e) { return false; }
    }

    @Transactional(readOnly = true)
    public tp_desarrollo.capital_humano.domain.Consultor buscarConsultor(String id) {
        return consultorDAO.findById(id).orElseThrow(() -> new IllegalArgumentException("Consultor inexistente"));
    }
}
