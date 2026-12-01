package cl.mastermartini.usuarios.api;

import cl.mastermartini.usuarios.domain.RolUsuario;
import cl.mastermartini.usuarios.domain.UsuarioEntity;

public record UsuarioResponse(Long id, String nombre, String email, String tipoNegocio,
                              String tamanioNegocio, String intereses, RolUsuario rol) {
    public static UsuarioResponse desde(UsuarioEntity usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(),
                usuario.getTipoNegocio(), usuario.getTamanioNegocio(), usuario.getIntereses(), usuario.getRol());
    }
}
