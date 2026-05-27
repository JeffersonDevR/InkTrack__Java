package com.adso.inktrack.infrastructure.adapter.out;
import com.adso.inktrack.domain.model.Proveedor;
import com.adso.inktrack.domain.model.Entrega;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EntregaRepository extends JpaRepository<Entrega, Long>, JpaSpecificationExecutor<Entrega> {

    List<Entrega> findByEstadoAndFechaEsperadaBetween(
            Entrega.EstadoEntrega estado,
            LocalDate startDate,
            LocalDate endDate);

    List<Entrega> findByProveedorAndEstado(Proveedor proveedor, Entrega.EstadoEntrega estado);

    List<Entrega> findByEstado(Entrega.EstadoEntrega estado);
}
