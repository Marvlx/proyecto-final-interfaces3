package pe.idat.colegiogenesis.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.idat.colegiogenesis.dto.StudentResponse;
import pe.idat.colegiogenesis.dto.TeacherResponse;
import pe.idat.colegiogenesis.exception.ResourceNotFoundException;
import pe.idat.colegiogenesis.model.Alumno;
import pe.idat.colegiogenesis.model.Docente;
import pe.idat.colegiogenesis.repository.AlumnoRepository;
import pe.idat.colegiogenesis.repository.DocenteRepository;

@Service
public class PeopleService {

    private final DocenteRepository docenteRepository;
    private final AlumnoRepository alumnoRepository;

    public PeopleService(DocenteRepository docenteRepository, AlumnoRepository alumnoRepository) {
        this.docenteRepository = docenteRepository;
        this.alumnoRepository = alumnoRepository;
    }

    @Transactional(readOnly = true)
    public List<TeacherResponse> teachers() {
        return docenteRepository.findAll().stream().map(this::teacherResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> students() {
        return alumnoRepository.findAll().stream().map(this::studentResponse).toList();
    }

    public Docente requireTeacher(Integer id) {
        return docenteRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos el docente."));
    }

    public Alumno requireStudent(Integer id) {
        return alumnoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos el alumno."));
    }

    private TeacherResponse teacherResponse(Docente teacher) {
        return new TeacherResponse(
            teacher.getIdDocente(), teacher.getUsuario().getIdUsuario(), teacher.getUsuario().getDni(),
            fullName(teacher.getUsuario().getNombre(), teacher.getUsuario().getApellido()),
            teacher.getEspecialidad(), teacher.getGradoAcademico(), teacher.getTelefono()
        );
    }

    private StudentResponse studentResponse(Alumno student) {
        return new StudentResponse(
            student.getIdAlumno(), student.getUsuario().getIdUsuario(), student.getUsuario().getDni(),
            fullName(student.getUsuario().getNombre(), student.getUsuario().getApellido()),
            student.getDniApoderado(), student.getTelefono(), student.getFechaNacimiento()
        );
    }

    private String fullName(String name, String lastName) {
        return name + " " + lastName;
    }
}
