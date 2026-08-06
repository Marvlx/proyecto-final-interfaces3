package pe.idat.colegiogenesis.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.idat.colegiogenesis.model.Docente;

public interface DocenteRepository extends JpaRepository<Docente, Integer> {
    Optional<Docente> findByUsuarioIdUsuario(Integer idUsuario);
    void deleteByUsuarioIdUsuario(Integer idUsuario);
}
