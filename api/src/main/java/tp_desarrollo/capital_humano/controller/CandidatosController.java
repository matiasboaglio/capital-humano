package tp_desarrollo.capital_humano.controller;

import java.util.List;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.service.GestorCandidatos;

@RestController
@RequestMapping("/api/candidatos")
@RequiredArgsConstructor
public class CandidatosController {
    private final GestorCandidatos gestor;

    @GetMapping
    public List<CandidatoDTO> buscar(
            @RequestParam(required=false) String nombre,
            @RequestParam(required=false) String apellido,
            @RequestParam(required=false) String nroCandidato) {

        return gestor.buscarCandidatos(new CandidatoNombreApellidoNroCandidatoDTO(nombre, apellido, nroCandidato));
    }

    @PostMapping("/importar")
    public ImportacionCandidatosResultadoDTO importar(@RequestParam("archivo") MultipartFile archivo) throws java.io.IOException {
        return gestor.importar(new String(archivo.getBytes(), StandardCharsets.UTF_8));
    }
}
