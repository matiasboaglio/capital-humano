package tp_desarrollo.capital_humano.domain;

import java.util.Date;
import java.util.Set;

public class BloqueCuestionario {
    private String idCuestionario;
    private Integer nroBloque;
    private boolean completado;
    private Date fechaCompletado;
    private Set<RespuestaCandidato> respuestaCandidatos;
}
