package com.adso.inktrack.infrastructure.adapter.out;
import com.adso.inktrack.domain.model.Producto;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductoRepository extends JpaRepository<Producto, Long>, JpaSpecificationExecutor<Producto> {

    // Find product by name
    Optional<Producto> findByNombre(String nombre);

    // Find product by description
    Optional<Producto> findByDescripcion(String descripcion);

    // Find product by price
    Optional<Producto> findByPrecio(BigDecimal precio);

    // Find product by stock
    Optional<Producto> findByStock(int stock);

    // Find product by name and description
    Optional<Producto> findByNombreAndDescripcion(String nombre, String descripcion);

}
