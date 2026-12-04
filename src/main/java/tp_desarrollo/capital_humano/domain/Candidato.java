package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import tp_desarrollo.capital_humano.enums.TipoGenero;
import tp_desarrollo.capital_humano.enums.TipoDocumento;

@Getter @Setter 
public class Candidato {
    private String idCandidato;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private TipoGenero genero;
    private TipoDocumento tipoDocumento;
    private String numeroDocumento;
    private String telefono;
    private Usuario usuario;
}
