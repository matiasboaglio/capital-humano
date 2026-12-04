package tp_desarrollo.capital_humano.domain;

import java.util.Date;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter 
public class BloqueCuestionario {
    private String idCuestionario;
    private Integer nroBloque;
    private boolean completado;
    private Date fechaCompletado;
    private Set<RespuestaCandidato> respuestaCandidatos;
}
