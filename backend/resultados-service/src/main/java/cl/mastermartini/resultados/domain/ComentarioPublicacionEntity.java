package cl.mastermartini.resultados.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "comentarios_publicaciones")
public class ComentarioPublicacionEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "publicacion_id", nullable = false)
    private Long publicacionId;
    @Column(name = "usuario_email", nullable = false, length = 160)
    private String usuarioEmail;
    @Column(nullable = false, length = 100)
    private String nombreAutor;
    @Column(nullable = false, length = 600)
    private String contenido;
    @Column(nullable = false)
    private Instant creadoEn = Instant.now();

    protected ComentarioPublicacionEntity() { }

    public ComentarioPublicacionEntity(Long publicacionId, String usuarioEmail,
                                       String nombreAutor, String contenido) {
        this.publicacionId = publicacionId;
        this.usuarioEmail = usuarioEmail;
        this.nombreAutor = nombreAutor;
        this.contenido = contenido;
    }

    public Long getId() { return id; }
    public Long getPublicacionId() { return publicacionId; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public String getNombreAutor() { return nombreAutor; }
    public String getContenido() { return contenido; }
    public Instant getCreadoEn() { return creadoEn; }
}
