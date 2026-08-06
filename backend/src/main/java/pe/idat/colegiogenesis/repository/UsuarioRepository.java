package pe.idat.colegiogenesis.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.idat.colegiogenesis.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByDni(String dni);
    boolean existsByDni(String dni);
    boolean existsByDniAndIdUsuarioNot(String dni, Integer idUsuario);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdUsuarioNot(String email, Integer idUsuario);
}
