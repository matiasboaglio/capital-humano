package tp_desarrollo.capital_humano.config;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration @RequiredArgsConstructor
public class ConfiguracionWeb implements WebMvcConfigurer {
    private final ControlAccesoWeb control;
    @Override public void addInterceptors(InterceptorRegistry registro) { registro.addInterceptor(control).addPathPatterns("/api/**"); }
}
