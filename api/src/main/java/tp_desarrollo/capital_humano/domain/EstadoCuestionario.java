package tp_desarrollo.capital_humano.domain;

public abstract class EstadoCuestionario {
    public void ingresar(Cuestionario c){
        //exc
    }
    public void responder(Cuestionario c){
        //exc
    }
    public void finalizar(Cuestionario c){
        //exc
    }
    public void expirar(Cuestionario c){
        //exc
    }
    protected void cambiar(Cuestionario c, EstadoCuestionario estado) {
        c.setEstado(estado);
        c.setFechaEstado(java.time.LocalDate.now());
        c.setFechaHoraEstado(java.time.LocalDateTime.now());
    }
    public abstract String getCodigo();
}
