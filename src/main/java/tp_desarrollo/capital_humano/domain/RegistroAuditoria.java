package tp_desarrollo.capital_humano.domain;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import lombok.Getter;
import lombok.Setter;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity 
@Table (name = "registro_auditoria")
@Getter @Setter
public class RegistroAuditoria {
    @Id
    @IdPrefijado(prefijo = "RA", secuencia = "seq_registro_auditoria")
    @Column (name = "id_registro")
    private String idRegistro;

    @Column (name = "id_entidad_afectada")
    private String idEntidadAfectada;

    @Column (name = "nombre_entidad_afectada")
    private String nombreEntidadAfectada;
    
    @Enumerated (EnumType.STRING)
    @Column (name = "descripcion")
    private TipoModificacion descripcion;
    
    @Column (name = "fecha_hora")
    private LocalDateTime fechaHora;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_consultor", nullable = false)
    private Consultor consultor;
}
