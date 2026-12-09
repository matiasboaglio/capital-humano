package tp_desarrollo.capital_humano.domain;

public class EstadoEnProceso extends EstadoCuestionario {
    public void ingresar(Cuestionario C){}
    @Override
    public void responder(Cuestionario C){}
    @Override
    public void finalizar(Cuestionario C){}
    @Override
    public void expirar(Cuestionario C){}
    @Override 
    public String getCodigo() {
        return "EN_PROCESO";
    }
}

