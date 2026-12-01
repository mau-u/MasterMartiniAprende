package cl.mastermartini.usuarios.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class UsuarioEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(nullable = false, length = 160)
    private String email;
    @Column(nullable = false, length = 100)
    private String passwordHash;
    @Column(nullable = false, length = 100)
    private String tipoNegocio;
    @Column(length = 80)
    private String tamanioNegocio;
    @Column(length = 250)
    private String intereses;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private RolUsuario rol;

    protected UsuarioEntity() { }

    public UsuarioEntity(String nombre, String email, String passwordHash, String tipoNegocio,
                         String tamanioNegocio, String intereses, RolUsuario rol) {
        this.nombre = nombre;
        this.email = email;
        this.passwordHash = passwordHash;
        this.tipoNegocio = tipoNegocio;
        this.tamanioNegocio = tamanioNegocio;
        this.intereses = intereses;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getTipoNegocio() { return tipoNegocio; }
    public String getTamanioNegocio() { return tamanioNegocio; }
    public String getIntereses() { return intereses; }
    public RolUsuario getRol() { return rol; }
    public void actualizarPerfil(String nombre, String tipoNegocio, String tamanioNegocio, String intereses) {
        this.nombre = nombre;
        this.tipoNegocio = tipoNegocio;
        this.tamanioNegocio = tamanioNegocio;
        this.intereses = intereses;
    }
    public void actualizarRol(RolUsuario rol) { this.rol = rol; }
    public void actualizarPassword(String passwordHash) { this.passwordHash = passwordHash; }
}
