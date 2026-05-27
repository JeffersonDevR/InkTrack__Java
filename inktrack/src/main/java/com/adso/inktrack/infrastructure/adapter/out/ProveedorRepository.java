package com.adso.inktrack.infrastructure.adapter.out;
import com.adso.inktrack.domain.model.Proveedor;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long>, JpaSpecificationExecutor<Proveedor> {

    List<Proveedor> findByActivoTrue();

    List<Proveedor> findByNombreContainingIgnoreCase(String nombre);
}
