package cl.mastermartini.resultados.api;
import cl.mastermartini.resultados.domain.ResultadoEntity;
import cl.mastermartini.resultados.domain.PublicacionEntity;
import cl.mastermartini.resultados.domain.ComentarioPublicacionEntity;
import cl.mastermartini.resultados.domain.MeGustaPublicacionEntity;
import cl.mastermartini.resultados.repository.ResultadoRepository;
import cl.mastermartini.resultados.repository.PublicacionRepository;
import cl.mastermartini.resultados.repository.ComentarioPublicacionRepository;
import cl.mastermartini.resultados.repository.MeGustaPublicacionRepository;
import cl.mastermartini.security.CurrentUser;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.io.IOException;
import java.util.Locale;
@RestController @RequestMapping("/api/results")
@Validated
public class ResultadoController {
    private final ResultadoRepository repository;
    private final PublicacionRepository publicaciones;
    private final ComentarioPublicacionRepository comentarios;
    private final MeGustaPublicacionRepository meGusta;
    private final Path carpetaImagenes;

    public ResultadoController(ResultadoRepository repository,
                               PublicacionRepository publicaciones,
                               ComentarioPublicacionRepository comentarios,
                               MeGustaPublicacionRepository meGusta,
                               @Value("${app.community.media-dir:./data/comunidad}") String carpetaImagenes) {
        this.repository = repository;
        this.publicaciones = publicaciones;
        this.comentarios = comentarios;
        this.meGusta = meGusta;
        this.carpetaImagenes = Paths.get(carpetaImagenes).toAbsolutePath().normalize();
    }

    @PostConstruct
    void prepararCarpetaImagenes() throws IOException { Files.createDirectories(carpetaImagenes); }

    @PostMapping @Transactional
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR')")
    public ResultadoResponse crear(@Valid @RequestBody ResultadoRequest request){
        ResultadoEntity entity=repository.save(new ResultadoEntity(CurrentUser.email(),request.cursoId(),request.nota(),request.fotoGuardadaEnDispositivo()));
        return ResultadoResponse.from(entity);
    }
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR')")
    public List<ResultadoResponse> misResultados(){return repository.findByUsuarioEmailOrderByCreadoEnDesc(CurrentUser.email()).stream().map(ResultadoResponse::from).toList();}
    @DeleteMapping("/{id}") @Transactional
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR')")
    public void eliminar(@PathVariable Long id){
        ResultadoEntity result=repository.findByIdAndUsuarioEmail(id,CurrentUser.email())
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No se encontró ese resultado."));
        repository.delete(result);
    }

    @GetMapping("/community/posts")
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR','INSTRUCTOR','ADMINISTRADOR')")
    public List<PublicacionResponse> publicaciones() {
        String email = CurrentUser.email();
        return publicaciones.findTop50ByOrderByCreadaEnDesc().stream()
                .map(post -> respuestaPublicacion(post, email)).toList();
    }

    @PostMapping(value = "/community/posts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR','INSTRUCTOR','ADMINISTRADOR')")
    @Transactional
    public PublicacionResponse publicar(
            @RequestParam("cursoId") Integer cursoId,
            @RequestParam("cursoTitulo") @Size(max = 140) String cursoTitulo,
            @RequestParam("nombreAutor") @Size(max = 100) String nombreAutor,
            @RequestParam(value = "mensaje", required = false) @Size(max = 800) String mensaje,
            @RequestParam("imagen") MultipartFile imagen) throws IOException {
        if (cursoId == null || cursoId < 1 || cursoTitulo == null || cursoTitulo.isBlank()
                || nombreAutor == null || nombreAutor.isBlank() || imagen == null || imagen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un curso, escribe tu nombre y agrega una foto.");
        }
        if (imagen.getSize() > 8L * 1024L * 1024L) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "La foto debe pesar menos de 8 MB.");
        }
        String extension = extensionSegura(imagen.getContentType());
        String archivo = UUID.randomUUID() + extension;
        Path destino = carpetaImagenes.resolve(archivo).normalize();
        if (!destino.startsWith(carpetaImagenes)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de imagen no válido.");
        }
        try (var entrada = imagen.getInputStream()) {
            Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
        }
        var guardada = publicaciones.save(new PublicacionEntity(CurrentUser.email(), nombreAutor.trim(),
                cursoId, cursoTitulo.trim(), limpiar(mensaje), archivo));
        return respuestaPublicacion(guardada, CurrentUser.email());
    }

    @PostMapping("/community/posts/{id}/likes")
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR','INSTRUCTOR','ADMINISTRADOR')")
    @Transactional
    public PublicacionResponse darMeGusta(@PathVariable Long id) {
        var post = buscarPublicacion(id);
        String email = CurrentUser.email();
        if (!meGusta.existsByPublicacionIdAndUsuarioEmail(id, email)) {
            meGusta.save(new MeGustaPublicacionEntity(id, email));
        }
        return respuestaPublicacion(post, email);
    }

    @DeleteMapping("/community/posts/{id}/likes")
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR','INSTRUCTOR','ADMINISTRADOR')")
    @Transactional
    public PublicacionResponse quitarMeGusta(@PathVariable Long id) {
        var post = buscarPublicacion(id);
        String email = CurrentUser.email();
        meGusta.deleteByPublicacionIdAndUsuarioEmail(id, email);
        return respuestaPublicacion(post, email);
    }

    @PostMapping("/community/posts/{id}/comments")
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR','INSTRUCTOR','ADMINISTRADOR')")
    @Transactional
    public PublicacionResponse comentar(@PathVariable Long id, @Valid @RequestBody ComentarioRequest request) {
        var post = buscarPublicacion(id);
        comentarios.save(new ComentarioPublicacionEntity(id, CurrentUser.email(),
                request.nombreAutor().trim(), request.contenido().trim()));
        return respuestaPublicacion(post, CurrentUser.email());
    }

    @DeleteMapping("/community/comments/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMINISTRADOR')")
    @Transactional
    public PublicacionResponse eliminarComentario(@PathVariable Long id) {
        var comentario = comentarios.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el comentario."));
        var publicacion = buscarPublicacion(comentario.getPublicacionId());
        comentarios.delete(comentario);
        return respuestaPublicacion(publicacion, CurrentUser.email());
    }

    @DeleteMapping("/community/posts/{id}")
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR','INSTRUCTOR','ADMINISTRADOR')")
    @Transactional
    public void borrarPublicacion(@PathVariable Long id) throws IOException {
        var post = buscarPublicacion(id);
        if (!post.getUsuarioEmail().equalsIgnoreCase(CurrentUser.email())
                && !CurrentUser.hasRole("ADMINISTRADOR")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes borrar tus propias publicaciones.");
        }
        comentarios.deleteByPublicacionId(id);
        meGusta.deleteByPublicacionId(id);
        publicaciones.delete(post);
        Files.deleteIfExists(carpetaImagenes.resolve(post.getArchivoImagen()).normalize());
    }

    @GetMapping("/community/photos/{filename:.+}")
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR','INSTRUCTOR','ADMINISTRADOR')")
    public ResponseEntity<Resource> foto(@PathVariable String filename) {
        if (!filename.matches("[A-Za-z0-9-]+\\.(jpg|png|webp)")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo de imagen no válido.");
        }
        Path archivo = carpetaImagenes.resolve(filename).normalize();
        if (!archivo.startsWith(carpetaImagenes) || !Files.exists(archivo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la fotografía.");
        }
        MediaType tipo = filename.endsWith(".png") ? MediaType.IMAGE_PNG
                : filename.endsWith(".webp") ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().header(HttpHeaders.CACHE_CONTROL, "private, max-age=300")
                .contentType(tipo).body(new FileSystemResource(archivo));
    }

    private PublicacionEntity buscarPublicacion(Long id) {
        return publicaciones.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró esa publicación."));
    }

    private PublicacionResponse respuestaPublicacion(PublicacionEntity post, String emailActual) {
        var comentariosPost = comentarios.findByPublicacionIdOrderByCreadoEnAsc(post.getId()).stream()
                .map(c -> new ComentarioResponse(c.getId(), c.getNombreAutor(), c.getUsuarioEmail(),
                        c.getContenido(), c.getCreadoEn())).toList();
        return new PublicacionResponse(post.getId(), post.getNombreAutor(), post.getUsuarioEmail(),
                post.getCursoId(), post.getCursoTitulo(), post.getMensaje(),
                "/api/results/community/photos/" + post.getArchivoImagen(),
                meGusta.countByPublicacionId(post.getId()),
                meGusta.existsByPublicacionIdAndUsuarioEmail(post.getId(), emailActual),
                post.getCreadaEn(), comentariosPost);
    }

    private static String extensionSegura(String contentType) {
        if (contentType == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo debe ser una imagen.");
        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg", "image/jpg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usa una imagen JPG, PNG o WebP.");
        };
    }

    private static String limpiar(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    public record ResultadoRequest(@Min(1) Integer cursoId,@Size(max=500) String nota,boolean fotoGuardadaEnDispositivo){}
    public record ResultadoResponse(Long id,Integer cursoId,String nota,boolean fotoGuardadaEnDispositivo,Instant creadoEn){
        static ResultadoResponse from(ResultadoEntity e){return new ResultadoResponse(e.getId(),e.getCursoId(),e.getNota(),e.isFotoGuardadaEnDispositivo(),e.getCreadoEn());}
    }
    public record ComentarioRequest(@NotBlank @Size(max = 100) String nombreAutor,
                                    @NotBlank @Size(max = 600) String contenido) { }
    public record ComentarioResponse(Long id, String nombreAutor, String usuarioEmail,
                                     String contenido, Instant creadoEn) { }
    public record PublicacionResponse(Long id, String nombreAutor, String usuarioEmail,
                                      Integer cursoId, String cursoTitulo, String mensaje,
                                      String imagenUrl, long cantidadMeGusta, boolean meGusta,
                                      Instant creadaEn, List<ComentarioResponse> comentarios) { }
}
