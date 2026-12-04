
package tp_desarrollo.capital_humano.domain;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class BloqueCuestionarioId implements Serializable {

    private String idCuestionario;
    private Integer nroBloque;
}
