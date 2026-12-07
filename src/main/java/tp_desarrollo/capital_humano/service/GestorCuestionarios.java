package tp_desarrollo.capital_humano.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.BloqueCuestionarioDTO;
import tp_desarrollo.capital_humano.dto.CuestionarioDTO;
import tp_desarrollo.capital_humano.dto.RespuestaCandidatoDTO;
import tp_desarrollo.capital_humano.enums.TipoDocumento;
import tp_desarrollo.capital_humano.exception.CuestionarioNotFoundException;
import tp_desarrollo.capital_humano.exception.CuestionarioVencidoException;
import tp_desarrollo.capital_humano.repository.CuestionarioDAO;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import tp_desarrollo.capital_humano.patrones.Observable;

@Service
@RequiredArgsConstructor
public class GestorCuestionarios extends Observable {

    @Autowired
    private final CuestionarioDAO cuestionarioDAO;

    @Autowired
    private final GestorResultadosCuestionario gestorResultadosCuestionario;

    @Autowired
    private final GestorCandidatos gestorCandidatos;

    @Autowired
    private final GestorFunciones gestorFunciones;

    public Cuestionario toEntity(CuestionarioDTO c){
        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setClaveCuestionario(c.claveCuestionario());
        cuestionario.setPreguntasPorBloque(c.preguntasPorBloque());
        cuestionario.setPreguntasPorFactor(c.preguntasPorFactor());
        cuestionario.setTiempoLimite(c.tiempoLimite());
        cuestionario.setFechaInicio(c.fechaInicio());
        cuestionario.setHoraInicio(c.horaInicio());
        cuestionario.setFechaFin(c.fechaFin());
        cuestionario.setFechaEstado(c.fechaEstado());
        cuestionario.setCantidadAccesos(c.cantidadAccesos());
        cuestionario.setUltimoIngreso(c.ultimoIngreso());
        cuestionario.setIdEvaluacion(c.idEvaluacion());
        cuestionario.setCandidato(gestorCandidatos.toEntity(gestorCandidatos.buscarPorId(c.idCandidato())));
        cuestionario.setFuncion(gestorFunciones.buscarPorId(c.idFuncion()));
        cuestionario.setEstado(c.estado());
        // ver si agregar Bloques y ResultadoEvaluacion
        return cuestionario;
    }

    public CuestionarioDTO toDTO(Cuestionario c){
        return new CuestionarioDTO(c.getIdCuestionario(),
                c.getClaveCuestionario(),
                c.getPreguntasPorBloque(),
                c.getPreguntasPorFactor(),
                c.getTiempoLimite(),
                c.getFechaInicio(),
                c.getHoraInicio(),
                c.getFechaFin(),
                c.getFechaEstado(),
                c.getCantidadAccesos(),
                c.getUltimoIngreso(),
                c.getIdEvaluacion(),
                c.getCandidato().getIdCandidato(),
                c.getEstado(),
                c.getFuncion().getIdFuncion(),
                gestorResultadosCuestionario.toResultadoCuestionarioDTO(c.getResultadoCuestionario()),
                c.getBloques().stream()
                        .map(this::toBloqueCuestionarioDTO)
                        .collect(Collectors.toSet()));
    }

    public BloqueCuestionarioDTO toBloqueCuestionarioDTO(BloqueCuestionario b){
        return new BloqueCuestionarioDTO(
                b.getCuestionario().getIdCuestionario(),
                b.getNroBloque(),
                b.isCompletado(),
                b.getFechaCompletado(),
                b.getRespuestaCandidatos().stream()
                        .map(this::toRespuestaCandidatoDTO)
                        .collect(Collectors.toSet())
        );
    }

    public RespuestaCandidatoDTO toRespuestaCandidatoDTO(RespuestaCandidato r){
        return new RespuestaCandidatoDTO(
                r.getIdCuestionario(),
                r.getNroBloque(),
                r.getPregunta().getIdPregunta(),
                r.getFechaHoraRespuesta(),
                r.getRespuesta().getIdOpcionRespuesta()
        );
    }

    @Transactional(readOnly = true)
    public List<CuestionarioDTO> buscarTodos(){
        return cuestionarioDAO.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CuestionarioDTO buscarPorClave(String clave) throws CuestionarioNotFoundException {
        Cuestionario cuestionario = cuestionarioDAO.findByClaveCuestionario(clave)
                .orElseThrow(() -> new CuestionarioNotFoundException("El cuestionario no fue encontrado"));

        return toDTO(cuestionario);
    }

    @Transactional(readOnly = true)
    public List<CuestionarioDTO> buscarPorCandidato(String idCandidato) {
        return cuestionarioDAO.findByCandidato_IdCandidato(idCandidato).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<CuestionarioDTO> buscarActivoOEnProceso(TipoDocumento t, String numero) {
        return cuestionarioDAO.findByCandidato_TipoDocumentoAndCandidato_NumeroDocumento(t, numero)
                .stream()
                .filter(c -> c.getEstado() instanceof EstadoActivo
                        || c.getEstado() instanceof EstadoEnProceso)
                .findFirst()
                .map(this::toDTO);
    }

    @Transactional
    public boolean guardar(CuestionarioDTO c) {
        Optional<Candidato> candidato = gestorCandidatos.buscarPorId(c.idCandidato());
        Optional<Funcion> funcion = gestorFunciones.buscarPorId(c.idFuncion());

        if (candidato.isEmpty() || funcion.isEmpty()) {
            return false;
        }

        cuestionarioDAO.save(toEntity(c));
        return true;
    }
    //Ver para que es este metodo y si lo vamos a hacer xd

    @Transactional(readOnly = true)
    public BloqueCuestionarioDTO obtenerBloqueActual(String clave) throws CuestionarioNotFoundException {

        Cuestionario cuestionario = cuestionarioDAO.findByClaveCuestionario(clave)
                .orElseThrow(() -> new CuestionarioNotFoundException("El cuestionario no fue encontrado"));

        return cuestionario.getBloques().stream()
                .filter(b -> !b.isCompletado())
                .min(Comparator.comparing(BloqueCuestionario::getNroBloque))
                .map(this::toBloqueCuestionarioDTO)
                .orElseThrow(() -> new IllegalStateException("El cuestionario no tiene bloques pendientes"));
    }

    public void validarVigencia(CuestionarioDTO c) throws CuestionarioVencidoException {
        LocalDate hoy = LocalDate.now();

        if (c.fechaFin() != null && hoy.isAfter(c.fechaFin())) {
            throw new CuestionarioVencidoException("El cuestionario ya venció");
        }

        if (c.tiempoLimite() != null && c.fechaInicio() != null && c.horaInicio() != null) {
            LocalDateTime limite = LocalDateTime.of(c.fechaInicio(), c.horaInicio())
                    .plusMinutes(c.tiempoLimite());
            if (LocalDateTime.now().isAfter(limite)) {
                throw new CuestionarioVencidoException("Se agotó el tiempo para hacer el cuestionario");
            }
        }
    }

}
