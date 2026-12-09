package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity
@Table (name = "opcion_respuesta")
@Getter @Setter
public class OpcionRespuesta {
    @Id
    @IdPrefijado(prefijo = "OP", secuencia = "seq_opcion_respuesta")
    @Column (name = "id_opcion_respuesta")
    private String idOpcionRespuesta;

    @Column (name = "nombre")
    private String nombre;

    @Column (name = "descripcion")
    private String descripcion;
    
    @Column (name = "puntaje")
    private BigDecimal puntaje;

    @Column (name = "orden")
    private Integer orden;
    
    @Column (name = "eliminado")
    private boolean eliminado;

    @Column(name = "descripcion_grupo")
    private String descripcionGrupo;
}
