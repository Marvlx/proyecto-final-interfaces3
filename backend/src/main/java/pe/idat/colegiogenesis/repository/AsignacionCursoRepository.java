package pe.idat.colegiogenesis.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.idat.colegiogenesis.model.AsignacionCurso;

public interface AsignacionCursoRepository extends JpaRepository<AsignacionCurso, Integer> {
    List<AsignacionCurso> findByDocenteUsuarioDni(String dni);
    boolean existsByDocenteIdDocenteAndCursoIdCurso(Integer idDocente, Integer idCurso);
    boolean existsByDocenteUsuarioDniAndCursoIdCursoAndEstadoTrue(String dni, Integer idCurso);
}
