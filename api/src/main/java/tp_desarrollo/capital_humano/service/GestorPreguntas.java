package tp_desarrollo.capital_humano.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.OpcionRespuesta;
import tp_desarrollo.capital_humano.domain.Pregunta;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import tp_desarrollo.capital_humano.repository.PreguntaDAO;
import tp_desarrollo.capital_humano.patrones.Observable;
import tp_desarrollo.capital_humano.domain.Factor;
import tp_desarrollo.capital_humano.domain.Competencia;
import tp_desarrollo.capital_humano.patrones.GeneradorPreguntas;

@Service
@RequiredArgsConstructor 
public class GestorPreguntas extends Observable {

    private final PreguntaDAO preguntaDAO;
    private final GestorOpciones gestorOpciones;
    private final GestorFactores gestorFactores;
    private final GeneradorPreguntas generadorPreguntas;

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
    public void eliminarPregunta(String idPregunta,String consultor){
    
        Pregunta p = buscarPorId(idPregunta);
    
        if(consultor == null || consultor.isBlank()){
            throw new IllegalArgumentException(
                "Debe identificarse el consultor responsable");
        }
    
        int registrosAfectados = preguntaDAO.eliminarLogicamente(idPregunta);
    
        if(registrosAfectados == 0){
            throw new IllegalArgumentException(
                "La pregunta no existe o ya está eliminada");
        }
    
        auditar(p,TipoModificacion.ELIMINACION,consultor);
    }

    private void validar(PreguntaDTO dto, Pregunta actual) {
        Validaciones.requeridos("Nombre",dto.nombre(),"Pregunta",dto.enunciado(),"Factor",dto.idFactor(),"Opción de respuesta",dto.idOpcionesRespuesta() == null || dto.idOpcionesRespuesta().isEmpty() ? null : "OK");

        List<String> largos = new ArrayList<>();

        if (dto.nombre().trim().length() > 255)
            largos.add("Nombre (255)");

        if (dto.enunciado().trim().length() > 2000)
            largos.add("Pregunta (2000)");

        if (dto.descripcion() != null && dto.descripcion().trim().length() > 2000)
            largos.add("Descripción (2000)");

        if (!largos.isEmpty())
            throw new IllegalArgumentException("Longitudes máximas excedidas: " + String.join(", ", largos));

        String nombre = Validaciones.texto(dto.nombre(), "Nombre", 255);
        String enunciado = Validaciones.texto(dto.enunciado(), "Pregunta", 2000);

        Validaciones.opcional(dto.descripcion(), 2000);

        if (dto.idFactor() == null || dto.idFactor().isBlank())
            throw new IllegalArgumentException("Seleccione un factor");
        if (dto.idOpcionesRespuesta() == null || dto.idOpcionesRespuesta().size() < 2)
            throw new IllegalArgumentException("Seleccione al menos dos opciones");

        for (Pregunta p : preguntaDAO.findByFactor_IdFactorAndEliminadoFalse(dto.idFactor())) {

            if (actual != null && Objects.equals(p.getIdPregunta(), actual.getIdPregunta()))
                continue;
            if (nombre.equalsIgnoreCase(p.getNombre()))
                throw new IllegalArgumentException("Nombre de pregunta repetido en el factor");
            if (enunciado.equalsIgnoreCase(p.getEnunciado()))
                throw new IllegalArgumentException("Enunciado repetido en el factor");

        }
    }

    private void aplicarPonderaciones(Pregunta p, List<OpcionRespuestaIdPuntajeDTO> valores) {

        if (valores == null)
            throw new IllegalArgumentException("Indique ponderaciones");

        Map<String, BigDecimal> puntos = new HashMap<>();

        for (var v : valores)
            if (puntos.put(v.idOpcionRespuesta(), Validaciones.ponderacion(v.puntaje())) != null)
                throw new IllegalArgumentException("Opción repetida");

        var ids = p.getOpcionesRespuesta()
                .stream()
                .map(OpcionRespuesta::getIdOpcionRespuesta)
                .collect(Collectors.toSet());

        if (!ids.equals(puntos.keySet()) || puntos.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(BigDecimal.TEN) != 0)
            throw new IllegalArgumentException("Las ponderaciones deben sumar 10 y corresponder a las opciones seleccionadas");

        var ordenes = p.getOpcionesRespuesta()
                .stream()
                .map(OpcionRespuesta::getOrden)
                .collect(Collectors.toSet());

        if (ordenes.size() != ids.size() || !ordenes.containsAll(java.util.stream.IntStream.rangeClosed(1, ids.size()).boxed().toList()))
            throw new IllegalArgumentException("Orden de opciones no consecutivo");

        if (p.getOpcionesRespuesta().stream().map(OpcionRespuesta::getNombre).distinct().count() != 1)
            throw new IllegalArgumentException("Seleccione opciones de un mismo grupo");

        p.getOpcionesRespuesta().forEach(o -> o.setPuntaje(puntos.get(o.getIdOpcionRespuesta())));
    }

    private void auditar(Pregunta p, TipoModificacion accion, String consultor) {
        notifyObservers(new EventoAuditoria("PREGUNTA", p.getIdPregunta(), accion, p.getNombre(), consultor, LocalDateTime.now()));
    }

    @Transactional
    public PreguntaDTO alta(PreguntaPonderacionesDTO datos, String consultor) {

        PreguntaDTO dto = datos.pregunta();
        validar(dto, null);

        Pregunta p = toEntity(dto);
        aplicarPonderaciones(p, datos.ponderaciones());
        p = preguntaDAO.save(p);

        auditar(p, TipoModificacion.ALTA, consultor);

        return toDTO(p);
    }

    @Transactional(readOnly = true)
    public List<PreguntaDTO> buscar(PreguntaNombreFactorCompetenciaDTO dto) {
        return preguntaDAO.findByEliminadoFalse()
                .stream()
                .filter(p ->
                        !p.getFactor().isEliminado()
                                && !p.getFactor().getCompetencia().isEliminado()
                                && Validaciones.contiene(p.getNombre(), dto.nombre())
                                && (dto.idFactor() == null
                                || dto.idFactor().isBlank()
                                || dto.idFactor().equals(p.getFactor().getIdFactor()))
                                && (dto.idCompetencia() == null
                                || dto.idCompetencia().isBlank()
                                || dto.idCompetencia().equals(p.getFactor().getCompetencia().getIdCompetencia()))
                )
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public PreguntaDTO modificar(String id, PreguntaPonderacionesDTO datos, String consultor) {
        Pregunta p = buscarPorId(id);
        PreguntaDTO dto = datos.pregunta();

        if (!p.getFactor().getIdFactor().equals(dto.idFactor()))
            throw new IllegalArgumentException("No se puede cambiar factor ni competencia");

        validar(dto, p);

        Map<String,OpcionRespuesta> anteriores = p.getOpcionesRespuesta()
                                                    .stream()
                                                    .collect(Collectors.toMap(OpcionRespuesta::getIdOpcionRespuesta, o -> o));

        Set<OpcionRespuesta> nuevas = dto.idOpcionesRespuesta()
                                            .stream()
                                            .sorted()
                                            .map(i -> anteriores.containsKey(i) ? anteriores.get(i) : gestorOpciones.buscarDisponiblePorId(i)).collect(Collectors.toSet());

        anteriores.values().stream().filter(o -> !nuevas.contains(o)).forEach(o -> o.setEliminado(true));

        p.getOpcionesRespuesta().clear();
        p.getOpcionesRespuesta().addAll(nuevas);

        aplicarPonderaciones(p, datos.ponderaciones());

        p.setNombre(Validaciones.texto(dto.nombre(), "Nombre", 255));
        p.setEnunciado(Validaciones.texto(dto.enunciado(), "Pregunta", 2000));
        p.setDescripcion(Validaciones.opcional(dto.descripcion(), 2000));

        auditar(p, TipoModificacion.MODIFICACION, consultor);

        return toDTO(p);
    }

    @Transactional(readOnly = true)
    public List<OpcionRespuestaDTO> opciones(String id) {
        return buscarPorId(id).getOpcionesRespuesta().stream().map(gestorOpciones::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public PreguntaGeneradaIADTO generarPreguntaIA(SolicitudGeneracionIADTO dto) {
    
        Validaciones.requeridos(
            "Competencia", dto.idCompetencia(),
            "Factor", dto.idFactor()
        );
    
        Factor factor = gestorFactores.buscarPorId(dto.idFactor());
        Competencia competencia = factor.getCompetencia();
    
        if (competencia.isEliminado()
                || !competencia.getIdCompetencia().equals(dto.idCompetencia())) {
            throw new IllegalArgumentException(
                "El factor no pertenece a una competencia activa seleccionada");
        }
    
        List<String> gruposOpcionesRespuesta = gestorOpciones
            .buscarOpcionesDisponibles()
            .stream()
            .collect(Collectors.groupingBy(OpcionRespuesta::getNombre))
            .entrySet()
            .stream()
            .filter(g -> g.getValue().size() >= 2)
            .map(Map.Entry::getKey)
            .sorted()
            .toList();
    
        if (gruposOpcionesRespuesta.isEmpty()) {
            throw new IllegalStateException(
                "No existen grupos de opciones de respuesta disponibles");
        }
    
        return generadorPreguntas.generar(
            competencia.getNombre(),
            competencia.getDescripcion(),
            factor.getNombre(),
            factor.getDescripcion(),
            gruposOpcionesRespuesta
        );
    }

}
