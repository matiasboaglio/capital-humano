package tp_desarrollo.capital_humano.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.service.*;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/puestos")
@RequiredArgsConstructor
public class PuestosController {
    private final CoordinadorAltaFuncion puestos;
    private final GestorFunciones funciones;

    @GetMapping
    public List<FuncionDTO> buscar(
            @RequestParam(required=false) String codigo,
            @RequestParam(required=false) String nombre,
            @RequestParam(required=false) String empresa) {

        return funciones.buscar(new FuncionCodigoNombreEmpresaDTO(codigo, nombre, empresa));
    }

    @PostMapping
    public FuncionDTO alta(@RequestBody FuncionDTO dto) {
        return puestos.alta(dto);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable String id, HttpSession sesion) {
        funciones.eliminarFuncion(id, (String) sesion.getAttribute("id"));
    }
}
