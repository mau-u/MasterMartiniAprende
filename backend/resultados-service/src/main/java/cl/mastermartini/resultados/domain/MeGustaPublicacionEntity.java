package cl.mastermartini.resultados.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "me_gusta_publicaciones", uniqueConstraints =
        @UniqueConstraint(columnNames = {"publicacion_id", "usuario_email"}))
public class MeGustaPublicacionEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "publicacion_id", nullable = false)
    private Long publicacionId;
    @Column(name = "usuario_email", nullable = false, length = 160)
    private String usuarioEmail;
    @Column(nullable = false)
    private Instant creadoEn = Instant.now();

    protected MeGustaPublicacionEntity() { }
    public MeGustaPublicacionEntity(Long publicacionId, String usuarioEmail) {
        this.publicacionId = publicacionId;
        this.usuarioEmail = usuarioEmail;
    }
    public Long getId() { return id; }
    public Long getPublicacionId() { return publicacionId; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public Instant getCreadoEn() { return creadoEn; }
}
