package tp_desarrollo.capital_humano.domain;

import tp_desarrollo.capital_humano.idclass.BloqueCuestionarioId;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;

@Entity
@Table (name = "bloque_cuestionario")
@IdClass (BloqueCuestionarioId.class)
@Getter @Setter
public class BloqueCuestionario {
    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cuestionario", nullable = false)
    private Cuestionario cuestionario;

    @Id
    @Column(name = "nro_bloque")
    private Integer nroBloque;

    @Column(name = "completado", nullable = false)
    private boolean completado;

    @Column(name = "fecha_completado")
    private LocalDateTime fechaCompletado;

    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumns({
        @JoinColumn(
            name = "id_cuestionario",
            referencedColumnName = "id_cuestionario",
            insertable = false,
            updatable = false
        ),
        @JoinColumn(
            name = "nro_bloque",
            referencedColumnName = "nro_bloque",
            insertable = false,
            updatable = false
        )
    })
    private Set<RespuestaCandidato> respuestaCandidatos =
        new HashSet<>();
}
