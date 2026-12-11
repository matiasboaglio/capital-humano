package tp_desarrollo.capital_humano.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.service.GestorFactores;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/factores")
@RequiredArgsConstructor
public class FactoresController {

    private final GestorFactores gestor;

    @GetMapping
    public List<FactorDTO> listar(@RequestParam(required = false) String idCompetencia){
        return gestor.listar(idCompetencia);
    }

    @PostMapping
    public FactorDTO alta(@RequestBody FactorDTO dto){
        return gestor.alta(dto);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable String id, HttpSession sesion){
        gestor.eliminarFactor(id, (String) sesion.getAttribute("id"));
    }
}