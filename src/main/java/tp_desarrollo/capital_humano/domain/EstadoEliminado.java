package tp_desarrollo.capital_humano.domain;

public class EstadoEliminado extends EstadoCuestionario {
    @Override
    public void ingresar(Cuestionario c) {
        throw new IllegalStateException("No se puede ingresar a un cuestionario eliminado.");
    }

    @Override
    public void responder(Cuestionario c) {
        throw new IllegalStateException("No se puede responder un cuestionario eliminado.");
    }

    @Override
    public void finalizar(Cuestionario c) {
        throw new IllegalStateException("No se puede finalizar un cuestionario eliminado.");
    }

    @Override
    public void expirar(Cuestionario c) {
        throw new IllegalStateException("No se puede expirar un cuestionario eliminado.");
    }

    @Override
    public String getCodigo() {
        return "ELIMINADO";
    }

}
