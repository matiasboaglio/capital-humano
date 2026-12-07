package tp_desarrollo.capital_humano.patrones;



public interface Observable {
    void addObserver(Observer o);
    boolean removeObserver(Observer o);
    void notifyObservers(EventoAuditoria e);
}