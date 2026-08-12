package pe.idat.colegiogenesis.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.idat.colegiogenesis.model.Matricula;

public interface MatriculaRepository extends JpaRepository<Matricula, Integer> {
    List<Matricula> findByAlumnoUsuarioDni(String dni);
    List<Matricula> findBySeccionIdSeccionInAndEstadoTrue(List<Integer> idsSeccion);
    long countBySeccionIdSeccionAndEstadoTrue(Integer idSeccion);
    boolean existsByAlumnoIdAlumnoAndSeccionIdSeccion(Integer idAlumno, Integer idSeccion);
    boolean existsByAlumnoIdAlumnoAndSeccionIdSeccionAndEstadoTrue(Integer idAlumno, Integer idSeccion);
}
