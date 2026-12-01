package cl.mastermartini.resultados.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "publicaciones_comunidad")
public class PublicacionEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 160)
    private String usuarioEmail;
    @Column(nullable = false, length = 100)
    private String nombreAutor;
    @Column(nullable = false)
    private Integer cursoId;
    @Column(nullable = false, length = 140)
    private String cursoTitulo;
    @Column(length = 800)
    private String mensaje;
    @Column(nullable = false, length = 100)
    private String archivoImagen;
    @Column(nullable = false)
    private Instant creadaEn = Instant.now();

    protected PublicacionEntity() { }

    public PublicacionEntity(String usuarioEmail, String nombreAutor, Integer cursoId,
                             String cursoTitulo, String mensaje, String archivoImagen) {
        this.usuarioEmail = usuarioEmail;
        this.nombreAutor = nombreAutor;
        this.cursoId = cursoId;
        this.cursoTitulo = cursoTitulo;
        this.mensaje = mensaje;
        this.archivoImagen = archivoImagen;
    }

    public Long getId() { return id; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public String getNombreAutor() { return nombreAutor; }
    public Integer getCursoId() { return cursoId; }
    public String getCursoTitulo() { return cursoTitulo; }
    public String getMensaje() { return mensaje; }
    public String getArchivoImagen() { return archivoImagen; }
    public Instant getCreadaEn() { return creadaEn; }
}
