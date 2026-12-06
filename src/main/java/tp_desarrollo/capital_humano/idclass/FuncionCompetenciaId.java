package tp_desarrollo.capital_humano.idclass;

import lombok.*;
import java.io.Serializable;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class FuncionCompetenciaId implements Serializable {

    private String funcion;
    private String competencia;
}