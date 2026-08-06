package pe.idat.colegiogenesis.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.idat.colegiogenesis.model.Curso;

public interface CursoRepository extends JpaRepository<Curso, Integer> {
    List<Curso> findBySeccionIdSeccion(Integer idSeccion);
}
