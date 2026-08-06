package pe.idat.colegiogenesis.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.idat.colegiogenesis.model.NotaCurso;

public interface NotaCursoRepository extends JpaRepository<NotaCurso, Integer> {
    List<NotaCurso> findByAlumnoUsuarioDni(String dni);
    List<NotaCurso> findByCursoIdCursoIn(List<Integer> idsCurso);
    long countByCursoIdCursoAndAlumnoIdAlumno(Integer idCurso, Integer idAlumno);
}
