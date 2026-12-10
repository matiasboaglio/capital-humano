package tp_desarrollo.capital_humano;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CapitalHumanoApplication {
	public static void main(String[] args) {
		iniciarAplicacion(args);
	}

	static void iniciarAplicacion(String[] args) {
		SpringApplication.run(CapitalHumanoApplication.class, args);
	}

}
