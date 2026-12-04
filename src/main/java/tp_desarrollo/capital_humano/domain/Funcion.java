package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.Set;

@Getter
@Setter
public class Funcion {
    private String idFuncion;
    private String nombre;
    private String empresa;
    private Date fechaFinalizacion;
    private String descripcion;
    private boolean eliminado;
    private Set<FuncionCompetencia> competencias;
}
