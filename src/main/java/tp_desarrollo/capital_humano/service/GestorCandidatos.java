package tp_desarrollo.capital_humano.service;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tp_desarrollo.capital_humano.domain.Candidato;
import tp_desarrollo.capital_humano.domain.Cuestionario;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.exception.CandidatoNotFoundException;
import tp_desarrollo.capital_humano.exception.CandidatoVacioException;
import tp_desarrollo.capital_humano.exception.CandidatosConActivosoEnprocesoException;
import tp_desarrollo.capital_humano.repository.CandidatoDAO;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GestorCandidatos {
    @Autowired
    private CandidatoDAO candidatoDAO;

    @Autowired
    private GestorCuestionarios gestorCuestionarios;

    @Autowired
    private GestorFunciones gestorFunciones;

   Candidato toEntity(CandidatoDTO c) {
       Candidato candidato = new Candidato();
       candidato.setIdCandidato(c.idCandidato());
       candidato.setNombre(c.nombre());
       candidato.setApellido(c.apellido());
       candidato.setFechaNacimiento(c.fechaNacimiento());
       candidato.setGenero(c.genero());
       candidato.setNacionalidad(c.nacionalidad());
       candidato.setEmail(c.email());
       candidato.setEscolaridad(c.escolaridad());
       candidato.setEliminado(c.eliminado());
       candidato.setTipoDocumento(c.tipoDocumento());
       candidato.setNumeroDocumento(c.numeroDocumento());
       candidato.setTelefono(c.telefono());
       return candidato;
   }

    CandidatoDTO toDTO(Candidato c){
        return new CandidatoDTO(c.getIdCandidato(),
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
                c.getTelefono()
        );
    }

    CandidatoClaveDTO toCandidatoClaveDTO(Candidato c, Cuestionario cuestionario){
        return new CandidatoClaveDTO(c.getIdCandidato(),
        c.getApellido(),
                c.getNombre(),
                c.getTipoDocumento(),
                c.getNumeroDocumento(),
                cuestionario.getClaveCuestionario());

    }

    CandidatoResumenDTO toCandidatoResumenDTO(Candidato c){
        return new CandidatoResumenDTO(c.getIdCandidato(),
                c.getApellido(),
                c.getNombre(),
                c.getTipoDocumento(),
                c.getNumeroDocumento());
    }

    @Transactional
    public CandidatoDTO buscarPorId(String id){
        Candidato candidato = candidatoDAO.findByidCandidatoAndEliminadoFalse(id)
                .orElseThrow(() -> new CandidatoNotFoundException("No se encontró el candidato"));
        return toDTO(candidato);
    }

    @Transactional
    public Set<CandidatoResumenDTO> buscarCandidatos(FiltroBusquedaCandidatoDTO filtro) {

        if ((filtro.nombre() == null || filtro.nombre().isBlank()) &&
                (filtro.apellido() == null || filtro.apellido().isBlank()) &&
                (filtro.numeroDocumento() == null || filtro.numeroDocumento().isBlank())) {

            throw new IllegalArgumentException("Debe ingresar al menos un filtro");
        }

        List<Candidato> candidatos = candidatoDAO.buscarCandidatos(
                filtro.nombre(),
                filtro.apellido(),
                filtro.numeroDocumento()
        );

        Set<CandidatoResumenDTO> resultado = new HashSet<>();

        for (Candidato candidato : candidatos) {
            resultado.add(toCandidatoResumenDTO(candidato));
        }

        return resultado;
    }

    public void validarCandidatos(Set<CandidatoDTO> candidatos) {

        if (candidatos == null || candidatos.isEmpty()) {
            throw new CandidatoVacioException("Debe seleccionar uno o más candidatos");
        }

        Set<String> candidatosBloqueados = new HashSet<>();

        for (CandidatoDTO candidatoDTO : candidatos) {

            String id = candidatoDTO.idCandidato();

            Candidato candidato = candidatoDAO.findByidCandidatoAndEliminadoFalse(id)
                    .orElseThrow(() -> new CandidatoNotFoundException("No se encontró el candidato: " + id));

            Optional<CuestionarioDTO> cuestionario =gestorCuestionarios.buscarActivoOEnProceso(
                            candidato.getTipoDocumento(),
                            candidato.getNumeroDocumento()
                    );

            if (cuestionario.isPresent()) {
                candidatosBloqueados.add(
                        candidato.getApellido() + " " + candidato.getNombre()
                );
            }
        }

        if (!candidatosBloqueados.isEmpty()) {
            throw new CandidatosConActivosoEnprocesoException("Los siguientes candidatos tienen cuestionarios activos o en proceso: "
                            + String.join(", ", candidatosBloqueados)
            );
        }
    }



}
