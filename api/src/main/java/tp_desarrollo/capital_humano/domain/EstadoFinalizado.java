package tp_desarrollo.capital_humano.domain;

public class EstadoFinalizado extends EstadoCuestionario {

    @Override
    public void responder(Cuestionario c) {
        throw new IllegalStateException(
            "El cuestionario se encuentra finalizado y no puede ser respondido");
    }

    @Override
    public String getCodigo() {
        return "FINALIZADO";
    }
}