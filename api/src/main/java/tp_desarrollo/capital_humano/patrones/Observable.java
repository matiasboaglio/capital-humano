package tp_desarrollo.capital_humano.patrones;

import java.util.ArrayList;
import java.util.List;

public abstract class Observable {

    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer o) {
        if (!observers.contains(o)) {
            observers.add(o);
        }
    }

    public boolean removeObserver(Observer o) {
        return observers.remove(o);
    }

    public void notifyObservers(EventoAuditoria e) {
        observers.forEach(o -> o.update(e));
    }
}