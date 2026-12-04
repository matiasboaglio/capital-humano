
package tp_desarrollo.capital_humano.domain;

import java.util.Date;
import java.util.Set;
import java.util.HashSet;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;

@Entity
@Table(name = "bloque_cuestionario")
@IdClass(BloqueCuestionarioId.class)
@Getter @Setter
public class BloqueCuestionario {

    @Id
    @Column(name = "id_cuestionario")
    private String idCuestionario;

    @Id
    @Column(name = "nro_bloque")
    private Integer nroBloque;

    private boolean completado;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_completado")
    private Date fechaCompletado;

    @OneToMany(
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JoinColumns({
            @JoinColumn(
                    name = "id_cuestionario",
                    referencedColumnName = "id_cuestionario"
            ),
            @JoinColumn(
                    name = "nro_bloque",
                    referencedColumnName = "nro_bloque"
            )
    })
    private Set<RespuestaCandidato> respuestaCandidatos = new HashSet<>();
}
