package tp_desarrollo.capital_humano.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tp_desarrollo.capital_humano.domain.Candidato;
import tp_desarrollo.capital_humano.domain.Cuestionario;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.enums.TipoDocumento;
import tp_desarrollo.capital_humano.enums.TipoGenero;
import tp_desarrollo.capital_humano.repository.CandidatoDAO;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GestorCandidatos {

    private final CandidatoDAO candidatoDAO;

    @Transactional(readOnly = true)
    public Candidato buscarEntidad(String id) {
        return candidatoDAO.findByidCandidatoAndEliminadoFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el candidato: " + id));
    }

    public CandidatoDTO toDTO(Candidato c) {
        return new CandidatoDTO(
                c.getIdCandidato(),
                c.getNombre(),
                c.getApellido(),
                c.getFechaNacimiento(),
                c.getGenero(),
                c.getNacionalidad(),
                c.getEmail(),
                c.getEscolaridad(),
                c.isEliminado(),
                c.getTipoDocumento(),
                c.getNumeroDocumento(),
                c.getTelefono(),
                c.getNroCandidato());
    }

    @Transactional
    public CandidatoDTO buscarPorId(String id){
        return toDTO(buscarEntidad(id));
    }

    @Transactional(readOnly = true)
    public List<CandidatoDTO> buscarCandidatos(CandidatoNombreApellidoNroCandidatoDTO filtro) {
        return candidatoDAO.findByEliminadoFalse().stream().filter(c
                -> Validaciones.contiene(c.getNombre(), filtro.nombre())
                && Validaciones.contiene(c.getApellido(), filtro.apellido())
                && Validaciones.contiene(c.getNroCandidato(), filtro.nroCandidato())).map(this::toDTO).toList();
    }

    CandidatoClaveDTO toCandidatoClaveDTO(Candidato c, Cuestionario cuestionario){
        return new CandidatoClaveDTO(c.getIdCandidato(),
                c.getApellido(),
                c.getNombre(),
                c.getTipoDocumento(),
                c.getNumeroDocumento(),
                cuestionario.getClaveCuestionario());

    }

    @Transactional
    public ImportacionCandidatosResultadoDTO importar(String csv) {
        List<List<String>> filas = leerCSV(csv);

        if (filas.isEmpty())
            throw new IllegalArgumentException("Archivo vacío");

        List<String> esperado = List.of("nro candidato", "apellido", "nombre", "nro documento", "tipo documento", "fecha de nacimiento", "género", "nacionalidad", "email", "escolaridad", "eliminado");

        if (filas.getFirst().size() != 11)
            throw new IllegalArgumentException("Cabecera CSV inválida: se requieren 11 columnas");

        var cabecera = filas.getFirst().stream()
                .map(s -> s.replace("\uFEFF", "")
                        .trim()
                        .toLowerCase(Locale.ROOT))
                .toList();

        for (int i = 0; i < 11; i++)
            if (!sinAcentos(cabecera.get(i)).equals(sinAcentos(esperado.get(i))))
                throw new IllegalArgumentException("Columna " + (i+1) + ": se esperaba " + esperado.get(i));

        int creados = 0, actualizados = 0, eliminados = 0;

        Set<String> vistos = new HashSet<>();

        for (int i = 1; i < filas.size(); i++) {
            List<String> f = filas.get(i);
            try {
                if (f.size() != 11)
                    throw new IllegalArgumentException("Se requieren 11 columnas");

                String nro = Validaciones.texto(f.get(0), "Nro candidato", 255);

                if (!vistos.add(nro))
                    throw new IllegalArgumentException("Número de candidato repetido en el CSV");

                var previo = candidatoDAO.findByNroCandidato(nro);

                Candidato c = previo.orElseGet(Candidato::new);

                boolean anterior = c.isEliminado();

                c.setNroCandidato(nro);
                c.setApellido(Validaciones.texto(f.get(1), "Apellido", 255));
                c.setNombre(Validaciones.texto(f.get(2), "Nombre", 255));
                c.setNumeroDocumento(Validaciones.texto(f.get(3), "Documento", 255));
                c.setTipoDocumento(TipoDocumento.valueOf(f.get(4).trim().toUpperCase(Locale.ROOT)));
                c.setFechaNacimiento(LocalDate.parse(f.get(5).trim()));

                if (c.getFechaNacimiento().isAfter(LocalDate.now()))
                    throw new IllegalArgumentException("Fecha de nacimiento futura");

                String genero = f.get(6).trim().toUpperCase(Locale.ROOT);

                if (!Set.of("H", "M").contains(genero))
                    throw new IllegalArgumentException("Género debe ser H o M");

                c.setGenero(TipoGenero.valueOf(genero));
                c.setNacionalidad(Validaciones.texto(f.get(7), "Nacionalidad", 255));
                c.setEmail(f.get(8).trim());

                if (!c.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
                    throw new IllegalArgumentException("Email inválido");

                c.setEscolaridad(Validaciones.texto(f.get(9), "Escolaridad", 255));

                String eliminado = f.get(10).trim().toLowerCase(Locale.ROOT);

                if (!Set.of("true", "false").contains(eliminado))
                    throw new IllegalArgumentException("Eliminado debe ser True o False");

                c.setEliminado(Boolean.parseBoolean(eliminado));

                if (c.isEliminado() && (previo.isEmpty() || !anterior))
                    eliminados++;

                else if (previo.isEmpty())
                    creados++;

                else actualizados++;

                candidatoDAO.save(c);
            } catch (RuntimeException e){
                throw new IllegalArgumentException("Fila " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return new ImportacionCandidatosResultadoDTO(creados, actualizados, eliminados);
    }

    private String sinAcentos(String s) {
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    static List<List<String>> leerCSV(String texto) {
        if (texto == null)
            throw new IllegalArgumentException("Archivo vacío");

        List<List<String>> filas = new ArrayList<>();
        List<String> fila = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean comillas = false;

        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '"') {
                if (comillas && i+1 < texto.length() && texto.charAt(i+1) == '"') { campo.append('"'); i++; }
                else comillas = !comillas;
            } else if (!comillas && c == ';') { fila.add(campo.toString()); campo.setLength(0); }
            else if (!comillas && (c == '\n' || c == '\r')) {
                if (c == '\r' && i+1 < texto.length() && texto.charAt(i+1) == '\n') i++;
                fila.add(campo.toString()); campo.setLength(0);
                if (fila.stream().anyMatch(v -> !v.isBlank())) filas.add(fila);
                fila = new ArrayList<>();
            } else campo.append(c);
        }

        if (comillas)
            throw new IllegalArgumentException("Comillas CSV sin cerrar");

        fila.add(campo.toString());

        if (fila.stream().anyMatch(v -> !v.isBlank()))
            filas.add(fila);

        return filas;
    }
}
