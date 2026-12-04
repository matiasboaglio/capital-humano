package tp_desarrollo.capital_humano.domain;

import java.sql.Time;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;


public class RegistroAuditoria {

    @Getter
    @Setter
    private String idRegistro;
    private String idEntidadAfectada;
    private TipoModificacion descripcion;
    private Date fecha;
    private Time hora;
    private String idUsuario;
}
