package tp_desarrollo.capital_humano.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "competencia_tecnica")
@Getter @Setter 
public class CompetenciaTecnica extends Competencia {
    @Column (name = "tecnologia", nullable = false)
    private String tecnologia;
}
