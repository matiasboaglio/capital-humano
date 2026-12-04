package tp_desarrollo.capital_humano.domain;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Getter @Setter 
public class Cuestionario {
    private String idCuestionario;
    private String claveCuestionario;
    private Integer preguntasPorBloque;
    private Integer preguntasPorFactor;
    private Integer tiempoLimite; // en minutos
    private LocalDate fechaInicio;
    private LocalTime horaInicio;
    private LocalDate fechaFin;
    private LocalDate fechaEstado;
    private Integer cantidadAccesos;
    private LocalDate ultimoIngreso;
    private String idEvaluacion;
    private Funcion funcion;
    private ResultadoCuestionario resultadoCuestionario;
    private Set<BloqueCuestionario> bloquesDelCuestionario;
}
