package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;


import java.util.Set;
@Getter
@Setter
public abstract class Competencia {
    private String idCompetencia;
    private String nombre;
    private String descripcion;
    private Set<Factor> factor;
    private Set<FuncionCompetencia> Funciones;
}
