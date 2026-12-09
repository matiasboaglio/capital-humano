package tp_desarrollo.capital_humano.dto;

public record FuncionCandidatosCompletosDTO(
    String idFuncion,
    String codigo,
    String nombre,
    String empresa,
    long candidatos,
    long evaluacionesCompletas
) {}
