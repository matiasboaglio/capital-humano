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
public class BloqueCuestionarioId implements Serializable {

    private String cuestionario;
    private Integer nroBloque;
}