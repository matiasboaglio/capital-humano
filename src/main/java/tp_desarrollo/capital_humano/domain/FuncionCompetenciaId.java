package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class FuncionCompetenciaId implements Serializable {
    @Column (name = "idFuncion", nullable = false)
    private String idFuncion;

    @Column (name = "idCompetencia", nullable = false)
    private String idCompetencia;
}
