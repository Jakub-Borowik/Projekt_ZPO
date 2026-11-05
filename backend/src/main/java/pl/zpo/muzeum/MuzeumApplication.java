package pl.zpo.muzeum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punkt startowy aplikacji. Adnotacja @SpringBootApplication każe Springowi
 * przeskanować ten pakiet i wszystkie podpakiety (config, controller, service...)
 * i utworzyć z oznaczonych klas obiekty (beany).
 */
@SpringBootApplication
public class MuzeumApplication {

    public static void main(String[] args) {
        SpringApplication.run(MuzeumApplication.class, args);
    }
}
