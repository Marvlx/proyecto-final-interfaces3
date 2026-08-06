package pe.idat.colegiogenesis.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import pe.idat.colegiogenesis.dto.UserRequest;
import pe.idat.colegiogenesis.dto.UserResponse;
import pe.idat.colegiogenesis.exception.BusinessException;
import pe.idat.colegiogenesis.exception.ResourceNotFoundException;
import pe.idat.colegiogenesis.model.Alumno;
import pe.idat.colegiogenesis.model.Docente;
import pe.idat.colegiogenesis.model.Rol;
import pe.idat.colegiogenesis.model.Usuario;
import pe.idat.colegiogenesis.repository.AlumnoRepository;
import pe.idat.colegiogenesis.repository.DocenteRepository;
import pe.idat.colegiogenesis.repository.RolRepository;
import pe.idat.colegiogenesis.repository.UsuarioRepository;

@Service
public class UserService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final DocenteRepository docenteRepository;
    private final AlumnoRepository alumnoRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
        UsuarioRepository usuarioRepository,
        RolRepository rolRepository,
        DocenteRepository docenteRepository,
        AlumnoRepository alumnoRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.docenteRepository = docenteRepository;
        this.alumnoRepository = alumnoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return usuarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Integer id) {
        return toResponse(requireUser(id));
    }

    @Transactional(readOnly = true)
    public UserResponse findByDni(String dni) {
        return toResponse(usuarioRepository.findByDni(dni)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos el usuario.")));
    }

    @Transactional(readOnly = true)
    public boolean existsByDni(String dni) {
        return usuarioRepository.existsByDni(dni);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return usuarioRepository.existsByEmailIgnoreCase(email);
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        validateUnique(request, null);
        if (!StringUtils.hasText(request.password())) {
            throw new BusinessException("La contrasena es obligatoria para un usuario nuevo.");
        }
        validateProfile(request);

        Usuario user = new Usuario();
        applyUser(user, request);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user = usuarioRepository.save(user);
        saveProfile(user, request);
        return toResponse(user);
    }

    @Transactional
    public UserResponse update(Integer id, UserRequest request) {
        Usuario user = requireUser(id);
        validateUnique(request, id);
        validateProfile(request);
        applyUser(user, request);
        if (StringUtils.hasText(request.password())) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        usuarioRepository.save(user);
        saveProfile(user, request);
        return toResponse(user);
    }

    @Transactional
    public void delete(Integer id) {
        Usuario user = requireUser(id);
        if ("ADMIN".equals(user.getRol().getNombreRol())) {
            long admins = usuarioRepository.findAll().stream()
                .filter(item -> "ADMIN".equals(item.getRol().getNombreRol()))
                .count();
            if (admins <= 1) throw new BusinessException("Debe existir al menos un administrador.");
        }
        docenteRepository.deleteByUsuarioIdUsuario(id);
        alumnoRepository.deleteByUsuarioIdUsuario(id);
        usuarioRepository.delete(user);
    }

    private void applyUser(Usuario user, UserRequest request) {
        Rol role = rolRepository.findByNombreRol(request.rol())
            .orElseThrow(() -> new BusinessException("El rol indicado no existe."));
        user.setDni(request.dni());
        user.setNombre(request.nombre().trim());
        user.setApellido(request.apellido().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setEstado(request.estado() == null || request.estado());
        user.setRol(role);
    }

    private void saveProfile(Usuario user, UserRequest request) {
        if ("PROFESOR".equals(request.rol())) {
            alumnoRepository.deleteByUsuarioIdUsuario(user.getIdUsuario());
            Docente profile = docenteRepository.findByUsuarioIdUsuario(user.getIdUsuario())
                .orElseGet(Docente::new);
            profile.setUsuario(user);
            profile.setEspecialidad(request.especialidad().trim());
            profile.setGradoAcademico(request.gradoAcademico().trim());
            profile.setTelefono(request.telefono().trim());
            docenteRepository.save(profile);
        } else if ("ESTUDIANTE".equals(request.rol())) {
            docenteRepository.deleteByUsuarioIdUsuario(user.getIdUsuario());
            Alumno profile = alumnoRepository.findByUsuarioIdUsuario(user.getIdUsuario())
                .orElseGet(Alumno::new);
            profile.setUsuario(user);
            profile.setDniApoderado(request.dniApoderado());
            profile.setTelefono(request.telefono().trim());
            profile.setFechaNacimiento(request.fechaNacimiento());
            alumnoRepository.save(profile);
        } else {
            docenteRepository.deleteByUsuarioIdUsuario(user.getIdUsuario());
            alumnoRepository.deleteByUsuarioIdUsuario(user.getIdUsuario());
        }
    }

    private void validateUnique(UserRequest request, Integer currentId) {
        boolean duplicateDni = currentId == null
            ? usuarioRepository.existsByDni(request.dni())
            : usuarioRepository.existsByDniAndIdUsuarioNot(request.dni(), currentId);
        boolean duplicateEmail = currentId == null
            ? usuarioRepository.existsByEmailIgnoreCase(request.email())
            : usuarioRepository.existsByEmailIgnoreCaseAndIdUsuarioNot(request.email(), currentId);
        if (duplicateDni) throw new BusinessException("Ya existe un usuario con ese DNI.");
        if (duplicateEmail) throw new BusinessException("Ya existe un usuario con ese correo.");
    }

    private void validateProfile(UserRequest request) {
        if ("PROFESOR".equals(request.rol()) &&
            (!StringUtils.hasText(request.especialidad()) ||
             !StringUtils.hasText(request.gradoAcademico()) ||
             !StringUtils.hasText(request.telefono()))) {
            throw new BusinessException("Completa especialidad, grado academico y telefono del docente.");
        }
        if ("ESTUDIANTE".equals(request.rol()) &&
            (!StringUtils.hasText(request.dniApoderado()) ||
             !StringUtils.hasText(request.telefono()) || request.fechaNacimiento() == null)) {
            throw new BusinessException("Completa DNI del apoderado, telefono y fecha de nacimiento del alumno.");
        }
    }

    private Usuario requireUser(Integer id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos el usuario."));
    }

    private UserResponse toResponse(Usuario user) {
        Docente teacher = docenteRepository.findByUsuarioIdUsuario(user.getIdUsuario()).orElse(null);
        Alumno student = alumnoRepository.findByUsuarioIdUsuario(user.getIdUsuario()).orElse(null);
        return new UserResponse(
            user.getIdUsuario(), user.getDni(), user.getNombre(), user.getApellido(), user.getEmail(),
            user.getEstado(), user.getFechaCreacion(), user.getRol().getNombreRol().toLowerCase(),
            teacher == null ? null : teacher.getIdDocente(),
            teacher == null ? null : teacher.getEspecialidad(),
            teacher == null ? null : teacher.getGradoAcademico(),
            teacher != null ? teacher.getTelefono() : student == null ? null : student.getTelefono(),
            student == null ? null : student.getIdAlumno(),
            student == null ? null : student.getDniApoderado(),
            student == null ? null : student.getFechaNacimiento()
        );
    }
}
