package cl.mastermartini.catalogo.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "solicitudes_productos")
public class SolicitudProductoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 160)
    private String usuarioEmail;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(nullable = false, length = 160)
    private String correoContacto;
    @Column(length = 30)
    private String telefono;
    @Column(length = 100)
    private String tipoNegocio;
    @Column(nullable = false, length = 4000)
    private String productosSeleccionados;
    @Column(length = 1000)
    private String mensaje;
    @Column(nullable = false)
    private Integer subtotalReferencia;
    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";
    @Column(nullable = false)
    private Instant creadaEn = Instant.now();

    protected SolicitudProductoEntity() { }

    public SolicitudProductoEntity(String usuarioEmail, String nombre, String correoContacto,
                                   String telefono, String tipoNegocio, String productosSeleccionados,
                                   String mensaje, Integer subtotalReferencia) {
        this.usuarioEmail = usuarioEmail;
        this.nombre = nombre;
        this.correoContacto = correoContacto;
        this.telefono = telefono;
        this.tipoNegocio = tipoNegocio;
        this.productosSeleccionados = productosSeleccionados;
        this.mensaje = mensaje;
        this.subtotalReferencia = subtotalReferencia;
    }

    public Long getId() { return id; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public String getNombre() { return nombre; }
    public String getCorreoContacto() { return correoContacto; }
    public String getTelefono() { return telefono; }
    public String getTipoNegocio() { return tipoNegocio; }
    public String getProductosSeleccionados() { return productosSeleccionados; }
    public String getMensaje() { return mensaje; }
    public Integer getSubtotalReferencia() { return subtotalReferencia; }
    public String getEstado() { return estado; }
    public Instant getCreadaEn() { return creadaEn; }
    public void actualizarEstado(String estado) { this.estado = estado; }
}
