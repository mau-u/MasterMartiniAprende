package cl.mastermartini.catalogo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "cl.mastermartini")
public class CatalogoApplication {
    public static void main(String[] args) { SpringApplication.run(CatalogoApplication.class, args); }
}
