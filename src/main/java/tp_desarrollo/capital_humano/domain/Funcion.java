package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
@Entity
@Table(name = "funcion")
@Getter @Setter
public class Funcion {
    @Id
    @Column(name = "id_funcion")
    private String idFuncion;

    @Column (name = "nombre", nullable = false)
    private String nombre;

    @Column (name = "empresa", nullable = false)
    private String empresa;

    @Temporal(TemporalType.DATE)
    @Column (name = "fechaFinalizacion", nullable = false)
    private Date fechaFinalizacion;

    @Column (name = "descripcion", nullable = false)
    private String descripcion;

    @Column (name = "eliminado", nullable = false)
    private boolean eliminado;

    @OneToMany(mappedBy = "funcion", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<FuncionCompetencia> competencias = new HashSet<>();
}
