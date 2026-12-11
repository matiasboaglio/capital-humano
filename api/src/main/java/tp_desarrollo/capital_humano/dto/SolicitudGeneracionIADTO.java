package tp_desarrollo.capital_humano.dto;

// Datos necesarios para solicitar la generación de una pregunta mediante inteligencia artificial.

public record SolicitudGeneracionIADTO(
    String idCompetencia,
    String idFactor
){}