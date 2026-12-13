package io.github.arthsz.rotas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RotasApplication {

    public static void main(String[] args) {
        SpringApplication.run(RotasApplication.class, args);
    }
}
