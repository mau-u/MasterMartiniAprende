package cl.mastermartini.usuarios.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "recuperaciones_password")
public class RecuperacionPasswordEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 160)
    private String email;
    @Column(nullable = false, length = 100)
    private String codigoHash;
    @Column(nullable = false)
    private Instant venceEn;
    @Column(nullable = false)
    private boolean usado;

    protected RecuperacionPasswordEntity() { }
    public RecuperacionPasswordEntity(String email, String codigoHash, Instant venceEn) {
        this.email = email; this.codigoHash = codigoHash; this.venceEn = venceEn; this.usado = false;
    }
    public String getEmail() { return email; }
    public String getCodigoHash() { return codigoHash; }
    public Instant getVenceEn() { return venceEn; }
    public boolean isUsado() { return usado; }
    public void marcarUsado() { this.usado = true; }
}
