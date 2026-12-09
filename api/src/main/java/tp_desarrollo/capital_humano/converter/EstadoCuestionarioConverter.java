package tp_desarrollo.capital_humano.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tp_desarrollo.capital_humano.domain.*;

@Converter
public class EstadoCuestionarioConverter implements AttributeConverter<EstadoCuestionario, String> {
    @Override
    public String convertToDatabaseColumn(EstadoCuestionario estado) {
        return estado == null ? null : estado.getCodigo();
    }

    @Override
    public EstadoCuestionario convertToEntityAttribute(String codigo) {

        if (codigo == null) {
            return null;
        }

        return switch (codigo) {
            case "ACTIVO" -> new EstadoActivo();
            case "EN_PROCESO" -> new EstadoEnProceso();
            case "FINALIZADO" -> new EstadoFinalizado();
            case "INCOMPLETO" -> new EstadoIncompleto();
            case "SIN_CONTESTAR" -> new EstadoSinContestar();
            case "ELIMINADO" -> new EstadoEliminado();

            default -> throw new IllegalArgumentException(
                "Estado desconocido: " + codigo
            );
        };
    }
}