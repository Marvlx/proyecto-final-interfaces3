package pe.idat.colegiogenesis.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import pe.idat.colegiogenesis.model.Usuario;
import pe.idat.colegiogenesis.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository repository;

    public UsuarioDetailsService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String dni) throws UsernameNotFoundException {
        Usuario user = repository.findByDni(dni)
            .orElseThrow(() -> new UsernameNotFoundException("Credenciales incorrectas."));
        return User.withUsername(user.getDni())
            .password(user.getPasswordHash())
            .roles(user.getRol().getNombreRol())
            .disabled(!Boolean.TRUE.equals(user.getEstado()))
            .build();
    }
}
