package tp_desarrollo.capital_humano.service;

import java.util.*;
import java.math.BigDecimal;
import tp_desarrollo.capital_humano.dto.*;
import java.time.LocalDateTime;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.OpcionRespuesta;
import tp_desarrollo.capital_humano.repository.OpcionRespuestaDAO;
import tp_desarrollo.capital_humano.patrones.Observable;

@Service
@RequiredArgsConstructor
public class GestorOpciones extends Observable {

    private final OpcionRespuestaDAO opRtaDAO;

    public OpcionRespuesta toEntity(OpcionRespuestaDTO opRtaDTO) {

        OpcionRespuesta opcionRespuesta = new OpcionRespuesta();

        if (opRtaDTO.idOpcionRespuesta() != null && !opRtaDTO.idOpcionRespuesta().isBlank()) {
            throw new IllegalArgumentException("El alta de opción no admite un ID existente");
        }
        opcionRespuesta.setNombre(opRtaDTO.nombre());
        opcionRespuesta.setDescripcion(opRtaDTO.descripcion());
        opcionRespuesta.setPuntaje(opRtaDTO.puntaje());
        opcionRespuesta.setOrden(opRtaDTO.orden());
        opcionRespuesta.setEliminado(false);

        return opcionRespuesta;
    }

    public OpcionRespuestaDTO toDTO(OpcionRespuesta opRta) {
        return new OpcionRespuestaDTO(
                opRta.getIdOpcionRespuesta(),
                opRta.getNombre(),
                opRta.getDescripcion(),
                opRta.getPuntaje(),
                opRta.getOrden(), opRta.isEliminado(), opRta.getDescripcionGrupo()
        );
    }

    @Transactional(readOnly = true)
    public OpcionRespuesta buscarPorId(String idOpRta) throws IllegalArgumentException {
        return opRtaDAO.findByIdOpcionRespuestaAndEliminadoFalse(idOpRta)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la opción de respuesta: " + idOpRta
                ));
    }

    @Transactional(readOnly = true)
    public List<OpcionRespuesta> buscarOpcionesDisponibles() {
        return opRtaDAO.buscarOpcionesDisponibles();
    }

    @Transactional
    public OpcionRespuesta buscarDisponiblePorId(String idOpRta) throws IllegalArgumentException {
        return opRtaDAO.buscarDisponiblePorId(idOpRta)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La opción no existe o no está disponible: " + idOpRta));
    }

    @Transactional
    public OpcionRespuesta guardarOpcionRespuesta(OpcionRespuestaDTO dto) {
        return opRtaDAO.save(toEntity(dto));
    }


    @Transactional(readOnly = true)
    public List<OpcionRespuestaDTO> buscar(OpcionRespuestaNombreDTO dto, boolean disponibles) {
        return (disponibles ? opRtaDAO.buscarOpcionesDisponibles() :
                opRtaDAO.findByEliminadoFalse()).stream().filter(o -> Validaciones.contiene(o.getNombre(), dto.nombre())).map(this::toDTO).toList();
    }
    @Transactional
    public List<OpcionRespuestaDTO> altaGrupo(OpcionRespuestaGrupoDTO dto) {
        Validaciones.requeridos("Nombre",dto.nombre(),"Descripción",dto.descripcion(),"Opciones",dto.opciones() == null || dto.opciones().isEmpty() ? null : "OK");
        String nombre = Validaciones.texto(dto.nombre(), "Nombre", 255);
        String descripcion = Validaciones.texto(dto.descripcion(), "Descripción", 255);
        if (opRtaDAO.existsByNombreIgnoreCase(nombre)) throw new IllegalArgumentException("Nombre repetido");
        if (dto.opciones() == null || dto.opciones().size() < 2) throw new IllegalArgumentException("Cargue al menos dos opciones");
        var ordenes = new HashSet<Integer>();
        var textos = new HashSet<String>();
        for (var o : dto.opciones()) {
            if (o.orden() == null || o.orden() < 1 || o.orden() > dto.opciones().size() || !ordenes.add(o.orden())) throw new IllegalArgumentException("El orden debe ser consecutivo desde 1");
            if (!textos.add(Validaciones.texto(o.descripcion(), "Opción", 255))) throw new IllegalArgumentException("Descripción repetida");
        }
        return dto.opciones().stream().map(o -> {
            var entidad = toEntity(new OpcionRespuestaDTO(null, nombre, Validaciones.texto(o.descripcion(), "Opción", 255), BigDecimal.ZERO, o.orden()));
            entidad.setDescripcionGrupo(descripcion);
            return toDTO(opRtaDAO.save(entidad));
        }).toList();
    }

    @Transactional(readOnly = true)
    public OpcionRespuesta buscarHistorica(String id) { return opRtaDAO.findById(id).orElseThrow(() -> new IllegalArgumentException("Opción inexistente")); }

    @Transactional(readOnly = true)
    public List<OpcionRespuestaGrupoDTO> grupos(String nombre) {
        return opRtaDAO.findByEliminadoFalse().stream()
                .filter(o -> Validaciones.contiene(o.getNombre(), nombre))
                .collect(java.util.stream.Collectors.groupingBy(OpcionRespuesta::getNombre)).entrySet().stream().sorted(Map.Entry.comparingByKey())
                .map(g -> new OpcionRespuestaGrupoDTO(g.getKey(), g.getValue().getFirst().getDescripcionGrupo(), g.getValue().stream().sorted(Comparator.comparing(OpcionRespuesta::getOrden))
                        .map(o -> new OpcionRespuestaOrdenDescripcionDTO(o.getOrden(), o.getDescripcion())).toList())).toList();
    }

    @Transactional
    public void eliminarOpcionRespuesta(String idOpcion, String consultor) {
        OpcionRespuesta o = buscarPorId(idOpcion);

        if (opRtaDAO.tienePreguntasAsociadas(idOpcion)) {
            throw new IllegalStateException(
                "La opción de respuesta " + o.getNombre() +
                " está siendo usada en la base de datos y no puede eliminarse");
        }

        if (consultor == null || consultor.isBlank()) {
            throw new IllegalArgumentException(
                "Debe identificarse el consultor responsable");
        }

        o.setEliminado(true);
        opRtaDAO.save(o);

        notifyObservers(new EventoAuditoria(
            "OPCION_RESPUESTA",
            o.getIdOpcionRespuesta(),
            TipoModificacion.ELIMINACION,
            o.getNombre(),
            consultor,
            LocalDateTime.now()
        ));
    }

    @Transactional
    public void eliminarGrupo(String nombre, String consultor) {
        Validaciones.requeridos(
            "Nombre", nombre,
            "Consultor", consultor
        );

        List<OpcionRespuesta> opciones =
            opRtaDAO.findByNombreIgnoreCaseAndEliminadoFalse(nombre);

        if (opciones.isEmpty()) {
            throw new IllegalArgumentException(
                "El grupo de opciones no existe o ya está eliminado");
        }

        for (OpcionRespuesta o : opciones) {
            if (opRtaDAO.tienePreguntasAsociadas(o.getIdOpcionRespuesta())) {
                throw new IllegalStateException(
                    "El grupo de opciones " + nombre +
                    " está siendo usado en la base de datos y no puede eliminarse");
            }
        }

        for (OpcionRespuesta o : opciones) {
            eliminarOpcionRespuesta(o.getIdOpcionRespuesta(), consultor);
        }
    }
}