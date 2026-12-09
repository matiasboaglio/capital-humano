package tp_desarrollo.capital_humano.patrones;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
@Component
public class AdaptadorGeneradorIA implements GeneradorPreguntas{
    @Value("${IA_URL:}") private String url;

    @Value("${IA_TOKEN:}") private String token;

    @Override public String generar(String competencia, String factor) {

        if (url == null || url.isBlank())
            throw new IllegalStateException("Generación IA no configurada");

        try {
            var request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "text/plain; charset=UTF-8");

            if (token != null && !token.isBlank())
                request.header("Authorization", "Bearer " + token);

            var respuesta = HttpClient.newHttpClient()
                    .send(request.POST(HttpRequest.BodyPublishers.ofString("Genera una pregunta cerrada en español sobre " + competencia + ", factor " + factor)).build(), HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() != 200) throw new IllegalStateException("Error del proveedor de IA");
            return respuesta.body();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Generación interrumpida", e);
        }
        catch (java.io.IOException e) {
            throw new IllegalStateException("No se pudo contactar al proveedor de IA", e);
        }
    }
}
