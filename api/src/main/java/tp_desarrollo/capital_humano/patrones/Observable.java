package tp_desarrollo.capital_humano.patrones;

import java.util.concurrent.CopyOnWriteArrayList;

public abstract class Observable {

    private final CopyOnWriteArrayList<Observer> observers = new CopyOnWriteArrayList<>();

    public void addObserver(Observer o) {
        observers.addIfAbsent(java.util.Objects.requireNonNull(o));
    }

    public boolean removeObserver(Observer o) {
        return observers.remove(o);
    }

    public void notifyObservers(EventoAuditoria e) {
        observers.forEach(o -> o.update(e));
    }
}