package pe.idat.colegiogenesis.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.idat.colegiogenesis.model.Rol;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    Optional<Rol> findByNombreRol(String nombreRol);
}
