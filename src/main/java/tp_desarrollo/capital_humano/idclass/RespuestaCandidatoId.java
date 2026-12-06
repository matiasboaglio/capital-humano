package tp_desarrollo.capital_humano.idclass;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class RespuestaCandidatoId implements Serializable {

    private String idCuestionario;
    private Integer nroBloque;
    private String pregunta;
}