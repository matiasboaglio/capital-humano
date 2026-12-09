package tp_desarrollo.capital_humano.domain;

public class EstadoEnProceso extends EstadoCuestionario {
    @Override
    public void ingresar(Cuestionario C){}

    @Override
    public void responder(Cuestionario C){}

    @Override
    public void finalizar(Cuestionario c) {
        c.setFechaHoraFin(java.time.LocalDateTime.now());
        cambiar(c, new EstadoFinalizado());
    }

    @Override
    public void expirar(Cuestionario c) {
        cambiar(c, new EstadoIncompleto());
    }

    @Override
    public String getCodigo(){
        return "EN_PROCESO";
    }
}