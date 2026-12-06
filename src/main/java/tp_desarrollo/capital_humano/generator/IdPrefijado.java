package tp_desarrollo.capital_humano.generator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.hibernate.annotations.IdGeneratorType;

/** Configura un identificador alfanumérico respaldado por una secuencia. */
@IdGeneratorType(IdPrefijadoGenerator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
public @interface IdPrefijado {
    String prefijo();
    String secuencia();
    int digitos() default 3;
}
