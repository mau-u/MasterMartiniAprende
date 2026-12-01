package cl.mastermartini.inscripciones.domain;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="inscripciones", uniqueConstraints=@UniqueConstraint(columnNames={"usuarioEmail","cursoId"}))
public class InscripcionEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=160) private String usuarioEmail;
    @Column(nullable=false) private Integer cursoId;
    @Column(nullable=false) private Instant creadaEn=Instant.now();
    protected InscripcionEntity() { }
    public InscripcionEntity(String email,Integer cursoId){this.usuarioEmail=email;this.cursoId=cursoId;}
    public Long getId(){return id;} public String getUsuarioEmail(){return usuarioEmail;}
    public Integer getCursoId(){return cursoId;} public Instant getCreadaEn(){return creadaEn;}
}
