package tp_desarrollo.capital_humano.service;

import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.OpcionRespuesta;
import tp_desarrollo.capital_humano.domain.Pregunta;
import tp_desarrollo.capital_humano.dto.PreguntaDTO;
import tp_desarrollo.capital_humano.repository.PreguntaDAO;
import tp_desarrollo.capital_humano.patrones.Observable;

@Service
@RequiredArgsConstructor 
public class GestorPreguntas extends Observable {

    private final PreguntaDAO preguntaDAO;
    private final GestorOpciones gestorOpciones;
    private final GestorFactores gestorFactores;

    public Pregunta toEntity(PreguntaDTO dto) throws IllegalArgumentException {
        Pregunta pregunta = new Pregunta();

        pregunta.setNombre(dto.nombre());
        pregunta.setEnunciado(dto.enunciado());
        pregunta.setDescripcion(dto.descripcion());
        pregunta.setEliminado(false);

        pregunta.setFactor(gestorFactores.buscarPorId(dto.idFactor()));

        Set<OpcionRespuesta> opcionesRespuesta = dto.idOpcionesRespuesta()
            .stream()
            .sorted()
            .map(gestorOpciones::buscarDisponiblePorId)
            .collect(Collectors.toCollection(HashSet::new));

        pregunta.setOpcionesRespuesta(opcionesRespuesta);

        return pregunta;
    }

    public PreguntaDTO toDTO(Pregunta pregunta) {
        return new PreguntaDTO(
            pregunta.getIdPregunta(),
            pregunta.getNombre(),
            pregunta.getEnunciado(),
            pregunta.getDescripcion(),
            pregunta.getFactor().getIdFactor(),
            pregunta.getOpcionesRespuesta()
                .stream()
                .map(OpcionRespuesta::getIdOpcionRespuesta)
                .collect(Collectors.toSet())
        );
    }

    @Transactional
    public Pregunta guardarPregunta(PreguntaDTO preguntaDTO) {
        Pregunta pregunta = toEntity(preguntaDTO);
        return preguntaDAO.save(pregunta);
    }

    @Transactional(readOnly = true)
    public PreguntaDTO buscarPreguntaDTO(String idPregunta) {
        return toDTO(buscarPorId(idPregunta));
    }

    @Transactional(readOnly = true)
    public Pregunta buscarPorId(String idPregunta) throws IllegalArgumentException {
        return preguntaDAO.findByIdPreguntaAndEliminadoFalse(idPregunta)
            .orElseThrow(() -> new IllegalArgumentException("No existe la pregunta: " + idPregunta));
    }

    @Transactional(readOnly = true)
    public List<Pregunta> buscarPreguntasActivas() {
        return preguntaDAO.findByEliminadoFalse();
    }

    @Transactional(readOnly = true)
    public List<Pregunta> buscarPreguntasPorNombre(String nombre) {
        return preguntaDAO.findByNombreContainingIgnoreCaseAndEliminadoFalse(nombre);
    }

    @Transactional(readOnly = true)
    public List<Pregunta> buscarPreguntasPorFactor(String idFactor) {
        return preguntaDAO.findByFactor_IdFactorAndEliminadoFalse(idFactor);
    }

    @Transactional
    public void eliminarPregunta(String idPregunta) throws IllegalArgumentException {

        int registrosAfectados = preguntaDAO.eliminarLogicamente(idPregunta);

        if (registrosAfectados == 0) {
            throw new IllegalArgumentException("La pregunta no existe o ya está eliminada");
        }
    }

}
