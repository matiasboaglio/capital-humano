package tp_desarrollo.capital_humano.service;

import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.patrones.*;

@Service
@RequiredArgsConstructor
public class GestorExportaciones {

    private final GestorCuestionarios gestorCuestionarios;
    private final List<EstrategiaExportacion> estrategias;

    public ArchivoDTO exportar(String id, String formato) {

        var evaluacion = gestorCuestionarios.datosEvaluacion(id);

        EstrategiaExportacion estrategia = estrategias.stream()
                .filter(e -> e.admiteFormato(formato))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Formato inválido: " + formato));

        String extension = formato.toLowerCase(Locale.ROOT);

        String nombre = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm"))
                + "-"
                + evaluacion.nombreFuncion()
                    .replaceAll("[^\\p{L}0-9_-]", "_")
                + "."
                + extension;

        Path temporal = null;

        try {

            temporal = Files.createTempFile(
                    "capital-humano-", "." + extension);

            List<String[]> filas = evaluacion.candidatos().stream()
                    .map(c -> new String[]{
                            c.apellido(),
                            c.nombre(),
                            c.tipoDocumento().name(),
                            c.numeroDocumento(),
                            c.claveIngreso()
                    })
                    .toList();

            Exportador exportador = new Exportador(estrategia);

            exportador.exportar(
                    List.of(
                            "Apellido",
                            "Nombre",
                            "Tipo documento",
                            "Nro documento",
                            "Clave de ingreso"
                    ),
                    filas,
                    temporal.toString()
            );

            return new ArchivoDTO(
                    nombre,
                    Files.readAllBytes(temporal),
                    estrategia.obtenerTipoMime(formato)
            );

        } catch (java.io.IOException e) {

            throw new IllegalStateException("No se pudo exportar", e);

        } finally {

            if (temporal != null) {
                try {
                    Files.deleteIfExists(temporal);
                } catch (java.io.IOException ignored) {
                }
            }
        }
    }
}