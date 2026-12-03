package cl.mastermartini.catalogo.service;

import cl.mastermartini.catalogo.domain.CursoEntity;
import cl.mastermartini.catalogo.repository.CursoRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"local", "aws"})
public class CatalogoDemoSeeder {
    @Bean ApplicationRunner crearCursosDemo(CursoRepository cursos) {
        return args -> {
            crearSiFalta(cursos, "Chocolate brillante", "Chocolatería",
                    "Aprende las técnicas básicas para trabajar con chocolate.", 5, "chocolate");
            crearSiFalta(cursos, "Pastelería de vitrina", "Pastelería",
                    "Descubre cómo preparar y presentar productos de pastelería.", 4, "pasteleria");
            crearSiFalta(cursos, "Masas y bollería", "Panadería",
                    "Aprende los fundamentos de las masas y la bollería.", 6, "masas");
            crearSiFalta(cursos, "Galletas decoradas para vender", "Pastelería",
                    "Prepara una masa pareja, corta piezas del mismo tamaño, hornéalas y decóralas para presentar o vender.", 5, "por_agregar");
            crearSiFalta(cursos, "Tartaletas y rellenos de vitrina", "Pastelería",
                    "Aprende a hornear bases crocantes, preparar crema pastelera y montar tartaletas de fruta.", 5, "por_agregar");
        };
    }

    private void crearSiFalta(CursoRepository cursos, String titulo, String categoria,
                              String descripcion, int clases, String imagenKey) {
        if (!cursos.existsByTitulo(titulo)) {
            cursos.save(new CursoEntity(titulo, categoria, descripcion, "Inicial", clases,
                    imagenKey, "instructor@demo.cl"));
        }
    }
}
