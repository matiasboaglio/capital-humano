package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "competencia_actitudinal")
@Getter @Setter 
public class CompetenciaActitudinal extends Competencia{
    @Column (name = "comportamiento", nullable = false)
    private String comportamiento;
}
