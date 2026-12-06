package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity
@Table(name = "consultor")
@Getter @Setter
public class Consultor {
    @Id
    @IdPrefijado(prefijo = "CT", secuencia = "seq_consultor")
    @Column(name = "id_consultor")
    private String idConsultor;

    @Column(name = "contrasena", nullable = false)
    private String contrasena;
}
