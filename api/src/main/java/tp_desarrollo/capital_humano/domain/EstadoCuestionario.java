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
    public abstract String getCodigo();
}
