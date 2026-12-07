package tp_desarrollo.capital_humano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.OpcionRespuesta;
import tp_desarrollo.capital_humano.dto.OpcionRespuestaDTO;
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
            opRta.getOrden()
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

}
