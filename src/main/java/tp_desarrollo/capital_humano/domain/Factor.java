package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Factor {
    private String idFactor;
    private String nombre;
    private String descripcion;
    private int nroOrden;
    private boolean eliminado;
    private Competencia competencia;
    private Set<Preguntas> preguntas;

}
