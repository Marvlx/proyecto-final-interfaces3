package pe.idat.colegiogenesis.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.idat.colegiogenesis.model.Alumno;

public interface AlumnoRepository extends JpaRepository<Alumno, Integer> {
    Optional<Alumno> findByUsuarioIdUsuario(Integer idUsuario);
    Optional<Alumno> findByUsuarioDni(String dni);
    void deleteByUsuarioIdUsuario(Integer idUsuario);
}
