package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import tp_desarrollo.capital_humano.enums.TipoGenero;
import tp_desarrollo.capital_humano.enums.TipoDocumento;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity 
@Table (name = "candidato")
@Getter @Setter 
public class Candidato {
    @Id
    @IdPrefijado(prefijo = "CA", secuencia = "seq_candidato")
    @Column (name = "id_candidato")
    private String idCandidato;

    @Column(name = "nro_candidato", nullable = false, unique = true)
    private String nroCandidato;

    @Column (name = "nombre")
    private String nombre;

    @Column (name = "apellido")
    private String apellido;

    @Column (name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Enumerated (EnumType.STRING)
    @Column (name = "genero")
    private TipoGenero genero;

    @Column (name = "nacionalidad")
    private String nacionalidad;

    @Column (name = "email")
    private String email;

    @Column (name = "escolaridad")
    private String escolaridad;

    @Column (name = "eliminado")
    private boolean eliminado;

    @Enumerated (EnumType.STRING)
    @Column (name = "tipo_documento")
    private TipoDocumento tipoDocumento;

    @Column (name = "numero_documento")
    private String numeroDocumento;

    @Column (name = "telefono")
    private String telefono;
}
