package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;
import tp_desarrollo.capital_humano.converter.EstadoCuestionarioConverter;
import tp_desarrollo.capital_humano.generator.IdPrefijado;

@Entity 
@Table (name = "cuestionario")
@Getter @Setter 
public class Cuestionario {
    @Id 
    @IdPrefijado(prefijo = "CU", secuencia = "seq_cuestionario")
    @Column(name = "id_cuestionario")
    private String idCuestionario;

    @Column (name = "clave_cuestionario")
    private String claveCuestionario;

    @Column (name = "preguntas_por_bloque")
    private Integer preguntasPorBloque;
    
    @Column (name = "preguntas_por_factor")
    private Integer preguntasPorFactor;
    
    @Column (name = "tiempo_limite")
    private Integer tiempoLimite; // en minutos
    
    @Column (name = "fecha_inicio")
    private LocalDate fechaInicio;
    
    @Column (name = "hora_inicio")
    private LocalTime horaInicio;
    
    @Column (name = "fecha_fin")
    private LocalDate fechaFin;
    
    @Column (name = "fecha_estado")
    private LocalDate fechaEstado;
    
    @Column (name = "cantidad_accesos")
    private Integer cantidadAccesos;
    
    @Column (name = "ultimo_ingreso")
    private LocalDate ultimoIngreso;
    
    @Column (name = "id_evaluacion")
    private String idEvaluacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_candidato", nullable = false)
    private Candidato candidato;

    @Convert(converter = EstadoCuestionarioConverter.class)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCuestionario estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_funcion", nullable = false)
    private Funcion funcion;

    @OneToOne (mappedBy = "cuestionario", fetch = FetchType.LAZY, optional = true, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private ResultadoCuestionario resultadoCuestionario;

    @OneToMany(mappedBy = "cuestionario", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<BloqueCuestionario> bloques = new HashSet<>();

    @Column(name = "fecha_hora_fin")
    private java.time.LocalDateTime fechaHoraFin;

    @Column(name = "fecha_hora_estado")
    private java.time.LocalDateTime fechaHoraEstado;
}
