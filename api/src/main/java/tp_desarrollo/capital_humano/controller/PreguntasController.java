package tp_desarrollo.capital_humano.controller;

import java.util.List;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.service.GestorPreguntas;

@RestController
@RequestMapping("/api/preguntas")
@RequiredArgsConstructor
public class PreguntasController {

    private final GestorPreguntas gestor;

    @GetMapping
    public List<PreguntaDTO> buscar(@RequestParam(required=false) String nombre, @RequestParam(required=false) String idFactor, @RequestParam(required=false) String idCompetencia) {
        return gestor.buscar(new PreguntaNombreFactorCompetenciaDTO(nombre,idFactor,idCompetencia));
    }

    @GetMapping("/{id}")
    public PreguntaDTO buscar(@PathVariable String id) {
        return gestor.buscarPreguntaDTO(id);
    }

    @GetMapping("/{id}/opciones")
    public List<OpcionRespuestaDTO> opciones(@PathVariable String id) {
        return gestor.opciones(id);
    }

    @PostMapping
    public PreguntaDTO alta(@RequestBody PreguntaPonderacionesDTO dto, HttpSession sesion) {
        return gestor.alta(dto,(String)sesion.getAttribute("id"));
    }

    @PutMapping("/{id}")
    public PreguntaDTO modificar(@PathVariable String id, @RequestBody PreguntaPonderacionesDTO dto, HttpSession sesion) {
        return gestor.modificar(id,dto,(String)sesion.getAttribute("id"));
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable String id,HttpSession sesion){
        gestor.eliminarPregunta(id,(String)sesion.getAttribute("id"));
    }

    @PostMapping("/generar")
    public PreguntaGeneradaIADTO generar(@RequestBody SolicitudGeneracionIADTO dto) {
        return gestor.generarPreguntaIA(dto);
    }
}