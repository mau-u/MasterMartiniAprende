package cl.mastermartini.resultados.domain;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="resultados_finales")
public class ResultadoEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=160) private String usuarioEmail;
    @Column(nullable=false) private Integer cursoId;
    @Column(length=500) private String nota;
    @Column(nullable=false) private boolean fotoGuardadaEnDispositivo;
    @Column(nullable=false) private Instant creadoEn=Instant.now();
    protected ResultadoEntity(){}
    public ResultadoEntity(String email,Integer curso,String nota,boolean fotoGuardada){usuarioEmail=email;cursoId=curso;this.nota=nota;fotoGuardadaEnDispositivo=fotoGuardada;}
    public Long getId(){return id;} public String getUsuarioEmail(){return usuarioEmail;}
    public Integer getCursoId(){return cursoId;} public String getNota(){return nota;}
    public boolean isFotoGuardadaEnDispositivo(){return fotoGuardadaEnDispositivo;} public Instant getCreadoEn(){return creadoEn;}
}
