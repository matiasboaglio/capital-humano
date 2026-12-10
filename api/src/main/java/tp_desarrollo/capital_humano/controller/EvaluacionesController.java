package tp_desarrollo.capital_humano.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.service.*;

@RestController
@RequestMapping("/api/evaluaciones")
@RequiredArgsConstructor
public class EvaluacionesController {
    private final GestorCuestionarios gestor;
    private final GestorExportaciones exportaciones;

    @PostMapping
    public EvaluacionResultadoDTO evaluar(@RequestBody EvaluacionFuncionCandidatosDTO dto) {
        return gestor.evaluar(dto);
    }

    @GetMapping
    public List<String> listar(@RequestParam String idFuncion) {
        return gestor.evaluaciones(idFuncion);
    }

    @GetMapping("/merito")
    public List<MeritoCandidatoDTO> merito(
                                @RequestParam String idFuncion,
                                @RequestParam(defaultValue="TODAS") String evaluacion) {

        return gestor.merito(idFuncion,evaluacion);
    }

    @GetMapping("/{id}/exportar")
    public ResponseEntity<byte[]> exportar(
                                @PathVariable String id,
                                @RequestParam(defaultValue="xls") String formato) {

        ArchivoDTO a = exportaciones.exportar(id, formato);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(a.nombre(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType(a.tipo()))
                .body(a.contenido());
    }

    @PostMapping("/validar")
    public void validar(@RequestBody EvaluacionFuncionCandidatosDTO dto) {
        gestor.validarEvaluacion(dto);
    }

    @GetMapping("/puestosmerito")
    public List<FuncionCandidatosCompletosDTO> puestosMerito(
                                    @RequestParam(required=false) String codigo,
                                    @RequestParam(required=false) String nombre,
                                    @RequestParam(required=false) String empresa) {

        return gestor.puestosMerito(new FuncionCodigoNombreEmpresaDTO(codigo,nombre,empresa));
    }
}
