package pe.idat.colegiogenesis.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.idat.colegiogenesis.dto.SectionRequest;
import pe.idat.colegiogenesis.dto.SectionResponse;
import pe.idat.colegiogenesis.exception.BusinessException;
import pe.idat.colegiogenesis.exception.ResourceNotFoundException;
import pe.idat.colegiogenesis.model.Seccion;
import pe.idat.colegiogenesis.repository.CursoRepository;
import pe.idat.colegiogenesis.repository.MatriculaRepository;
import pe.idat.colegiogenesis.repository.SeccionRepository;

@Service
public class SectionService {

    private final SeccionRepository seccionRepository;
    private final MatriculaRepository matriculaRepository;
    private final CursoRepository cursoRepository;

    public SectionService(
        SeccionRepository seccionRepository,
        MatriculaRepository matriculaRepository,
        CursoRepository cursoRepository
    ) {
        this.seccionRepository = seccionRepository;
        this.matriculaRepository = matriculaRepository;
        this.cursoRepository = cursoRepository;
    }

    @Transactional(readOnly = true)
    public List<SectionResponse> findAll() {
        return seccionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SectionResponse findById(Integer id) {
        return toResponse(requireSection(id));
    }

    @Transactional
    public SectionResponse create(SectionRequest request) {
        Seccion section = new Seccion();
        apply(section, request);
        return toResponse(seccionRepository.save(section));
    }

    @Transactional
    public SectionResponse update(Integer id, SectionRequest request) {
        Seccion section = requireSection(id);
        apply(section, request);
        return toResponse(seccionRepository.save(section));
    }

    @Transactional
    public void delete(Integer id) {
        Seccion section = requireSection(id);
        if (!cursoRepository.findBySeccionIdSeccion(id).isEmpty()) {
            throw new BusinessException("La seccion tiene cursos asociados y no puede eliminarse.");
        }
        seccionRepository.delete(section);
    }

    public Seccion requireSection(Integer id) {
        return seccionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos la seccion."));
    }

    private void apply(Seccion section, SectionRequest request) {
        section.setNombreSeccion(request.nombreSeccion().trim());
        section.setPeriodoAcademico(request.periodoAcademico().trim());
        section.setCapacidadMaxima(request.capacidadMaxima());
        section.setEstado(request.estado() == null || request.estado());
    }

    private SectionResponse toResponse(Seccion section) {
        return new SectionResponse(
            section.getIdSeccion(), section.getNombreSeccion(), section.getPeriodoAcademico(),
            section.getCapacidadMaxima(), section.getEstado(),
            matriculaRepository.countBySeccionIdSeccionAndEstadoTrue(section.getIdSeccion())
        );
    }
}
