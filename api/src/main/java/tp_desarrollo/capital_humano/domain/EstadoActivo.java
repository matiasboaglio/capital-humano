package tp_desarrollo.capital_humano.domain;

public class EstadoActivo extends EstadoCuestionario {
    @Override
    public void ingresar(Cuestionario c){
        c.setFechaInicio(java.time.LocalDate.now());
        c.setHoraInicio(java.time.LocalTime.now());
        cambiar(c, new EstadoEnProceso());
    }
    @Override
    public void expirar(Cuestionario c){
        cambiar(c, new EstadoSinContestar());
    }
    @Override
    public String getCodigo() {
        return "ACTIVO";
    }
}
