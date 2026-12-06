package tp_desarrollo.capital_humano.generator;

import java.lang.reflect.Member;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumSet;
import java.util.Locale;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;
import org.hibernate.generator.EventTypeSets;
import org.hibernate.generator.GeneratorCreationContext;

/** Genera IDs antes del INSERT, usando la conexión administrada por Hibernate. */
public class IdPrefijadoGenerator implements BeforeExecutionGenerator {
    private final String prefijo;
    private final String secuencia;
    private final int digitos;

    public IdPrefijadoGenerator(IdPrefijado config, Member member,
                                GeneratorCreationContext context) {
        this.prefijo = config.prefijo();
        this.secuencia = config.secuencia();
        this.digitos = config.digitos();
    }

    /** Obtiene un número único de PostgreSQL y le aplica el formato configurado. */
    @Override
    public Object generate(SharedSessionContractImplementor session,
                           Object owner, Object currentValue, EventType eventType) {
        long numero = session.doReturningWork(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT nextval(CAST(? AS regclass))")) {
                statement.setString(1, secuencia);
                try (ResultSet resultado = statement.executeQuery()) {
                    if (!resultado.next()) {
                        throw new SQLException("La secuencia no devolvió un valor: " + secuencia);
                    }
                    return resultado.getLong(1);
                }
            }
        });
        return prefijo + String.format(Locale.ROOT, "%0" + digitos + "d", numero);
    }

    /** Los identificadores se generan únicamente en las inserciones. */
    @Override
    public EnumSet<EventType> getEventTypes() {
        return EventTypeSets.INSERT_ONLY;
    }
}
