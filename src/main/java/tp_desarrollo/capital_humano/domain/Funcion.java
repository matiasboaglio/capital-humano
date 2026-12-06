package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity
@Table(name = "funcion")
@Getter @Setter
public class Funcion {
    @Id
    @IdPrefijado(prefijo = "FU", secuencia = "seq_funcion")
    @Column(name = "id_funcion")
    private String idFuncion;

    @Column (name = "nombre", nullable = false)
    private String nombre;

    @Column (name = "empresa", nullable = false)
    private String empresa;

    @Column (name = "fechaFinalizacion", nullable = false)
    private LocalDate fechaFinalizacion;

    @Column (name = "descripcion", nullable = false)
    private String descripcion;

    @Column (name = "eliminado", nullable = false)
    private boolean eliminado;

    @OneToMany(mappedBy = "funcion", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<FuncionCompetencia> competencias = new HashSet<>();
}
