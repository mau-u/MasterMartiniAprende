package cl.mastermartini.progreso.domain;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="clases_completadas",uniqueConstraints=@UniqueConstraint(columnNames={"usuarioEmail","cursoId","numeroClase"}))
public class ClaseCompletadaEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=160) private String usuarioEmail;
    @Column(nullable=false) private Integer cursoId;
    @Column(nullable=false) private Integer numeroClase;
    @Column(nullable=false) private Instant completadaEn=Instant.now();
    protected ClaseCompletadaEntity(){}
    public ClaseCompletadaEntity(String email,Integer curso,Integer numero){usuarioEmail=email;cursoId=curso;numeroClase=numero;}
    public Long getId(){return id;} public String getUsuarioEmail(){return usuarioEmail;}
    public Integer getCursoId(){return cursoId;} public Integer getNumeroClase(){return numeroClase;}
    public Instant getCompletadaEn(){return completadaEn;}
}
