package tp_desarrollo.capital_humano.service;

import tp_desarrollo.capital_humano.patrones.Observable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.Funcion;
import tp_desarrollo.capital_humano.repository.FuncionDAO;

@Service 
@RequiredArgsConstructor 
public class GestorFunciones extends Observable {

    private final FuncionDAO funcionDAO;

    @Transactional(readOnly = true)
    public Funcion buscarPorId(String idFuncion) throws IllegalArgumentException {
        return funcionDAO.findByIdFuncionAndEliminadoFalse(idFuncion)
            .orElseThrow(() -> new IllegalArgumentException(
                "No existe la función: " + idFuncion
            ));
    }
    
}
