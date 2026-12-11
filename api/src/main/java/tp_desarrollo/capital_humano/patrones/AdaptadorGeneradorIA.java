package tp_desarrollo.capital_humano.patrones;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import tp_desarrollo.capital_humano.dto.PreguntaGeneradaIADTO;

// Adaptador del servicio externo de inteligencia artificial. Implementa el patrón Adapter.

@Component
public class AdaptadorGeneradorIA implements GeneradorPreguntas {

    private final RestClient cliente = RestClient.create();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${ia.api-key:}")
    private String apiKey;

    @Value("${ia.modelo}")
    private String modelo;

    @Override
    public PreguntaGeneradaIADTO generar(
            String competencia,
            String descripcionCompetencia,
            String factor,
            String descripcionFactor,
            List<String> gruposOpcionesRespuesta) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                "El servicio de inteligencia artificial no está configurado");
        }

        String prompt = """
            Generá una pregunta de evaluación laboral en español.

            Competencia: %s
            Descripción de la competencia: %s
            Factor: %s
            Descripción del factor: %s

            Grupos de opciones de respuesta disponibles: %s

            Requisitos:
            - La pregunta debe estar relacionada con el factor indicado.
            - Debe evaluar conocimientos o conductas laborales observables.
            - El nombre no debe superar los 255 caracteres.
            - El enunciado no debe superar los 2000 caracteres.
            - La descripción no debe superar los 2000 caracteres.
            - Seleccioná exactamente uno de los grupos disponibles.
            - No inventes grupos de opciones de respuesta.

            Devolvé exclusivamente un objeto JSON con esta estructura:

            {
                "nombre": "",
                "enunciado": "",
                "descripcion": "",
                "grupoOpcionesRespuesta": ""
            }
            """.formatted(
                competencia,
                descripcionCompetencia,
                factor,
                descripcionFactor,
                gruposOpcionesRespuesta
            );

        Map<String, Object> solicitud = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", prompt)
                ))
            ),
            "generationConfig", Map.of(
                "responseMimeType", "application/json"
            )
        );

        try {
            String respuesta = cliente.post()
                .uri("https://generativelanguage.googleapis.com/v1beta/models/"
                        + modelo + ":generateContent")
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(solicitud)
                .retrieve()
                .body(String.class);

            JsonNode json = mapper.readTree(respuesta);

            String contenido = json.path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text")
                .asString();

            if (contenido == null || contenido.isBlank()) {
                throw new IllegalStateException(
                    "La inteligencia artificial no generó una pregunta");
            }

            PreguntaGeneradaIADTO pregunta = mapper.readValue(
                contenido, PreguntaGeneradaIADTO.class);

            if (pregunta == null
                    || pregunta.nombre() == null
                    || pregunta.nombre().isBlank()
                    || pregunta.enunciado() == null
                    || pregunta.enunciado().isBlank()
                    || !gruposOpcionesRespuesta.contains(
                        pregunta.grupoOpcionesRespuesta())) {
                throw new IllegalStateException(
                    "La pregunta generada contiene datos inválidos");
            }

            return pregunta;

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(
                "No se pudo generar la pregunta mediante inteligencia artificial",
                e);
        }
    }
}