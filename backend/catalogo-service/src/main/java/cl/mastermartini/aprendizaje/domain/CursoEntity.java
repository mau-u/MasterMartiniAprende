package cl.mastermartini.catalogo.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "cursos")
public class CursoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, length = 120)
    private String titulo;
    @Column(nullable = false, length = 80)
    private String categoria;
    @Column(nullable = false, length = 1000)
    private String descripcion;
    @Column(nullable = false, length = 40)
    private String nivel;
    @Column(nullable = false)
    private int cantidadClases;
    @Column(length = 80)
    private String imagenKey;
    @Column(nullable = false, length = 160)
    private String instructorEmail;
    @Column(nullable = false)
    private boolean activo = true;
    @Column(name = "clases_json", columnDefinition = "TEXT")
    private String clasesJson;

    protected CursoEntity() { }
    public CursoEntity(String titulo, String categoria, String descripcion, String nivel,
                       int cantidadClases, String imagenKey, String instructorEmail) {
        this(titulo, categoria, descripcion, nivel, cantidadClases, imagenKey, instructorEmail, null);
    }
    public CursoEntity(String titulo, String categoria, String descripcion, String nivel,
                       int cantidadClases, String imagenKey, String instructorEmail, String clasesJson) {
        this.titulo = titulo; this.categoria = categoria; this.descripcion = descripcion;
        this.nivel = nivel; this.cantidadClases = cantidadClases; this.imagenKey = imagenKey;
        this.instructorEmail = instructorEmail; this.activo = true; this.clasesJson = clasesJson;
    }
    public Integer getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getCategoria() { return categoria; }
    public String getDescripcion() { return descripcion; }
    public String getNivel() { return nivel; }
    public int getCantidadClases() { return cantidadClases; }
    public String getImagenKey() { return imagenKey; }
    public String getInstructorEmail() { return instructorEmail; }
    public String getClasesJson() { return clasesJson; }
    public boolean isActivo() { return activo; }
    public void actualizar(String titulo, String categoria, String descripcion, String nivel,
                           int cantidadClases, String imagenKey) {
        actualizar(titulo, categoria, descripcion, nivel, cantidadClases, imagenKey, clasesJson);
    }
    public void actualizar(String titulo, String categoria, String descripcion, String nivel,
                           int cantidadClases, String imagenKey, String clasesJson) {
        this.titulo = titulo; this.categoria = categoria; this.descripcion = descripcion;
        this.nivel = nivel; this.cantidadClases = cantidadClases; this.imagenKey = imagenKey;
        this.clasesJson = clasesJson;
    }
    public void desactivar() { this.activo = false; }
}
