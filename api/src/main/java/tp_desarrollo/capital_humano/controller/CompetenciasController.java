package tp_desarrollo.capital_humano.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.service.GestorCompetencias;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/competencias")
@RequiredArgsConstructor
public class CompetenciasController {

    private final GestorCompetencias gestor;

    @GetMapping
    public List<CompetenciaDTO> listar(){
        return gestor.listar();
    }

    @GetMapping("/{id}")
    public CompetenciaDTO buscar(@PathVariable String id){
        return gestor.buscarCompetenciaDTO(id);
    }

    @PostMapping
    public CompetenciaDTO alta(@RequestBody CompetenciaDTO dto){
        return gestor.alta(dto);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable String id, HttpSession sesion) {
        gestor.eliminarCompetencia(id, (String) sesion.getAttribute("id"));
    }
}