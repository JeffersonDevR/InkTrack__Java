package com.adso.inktrack.infrastructure.adapter.out;
import com.adso.inktrack.domain.model.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VentaRepository extends JpaRepository<Venta, Long>, JpaSpecificationExecutor<Venta> {

    List<Venta> findByFechaVentaBetween(LocalDateTime start, LocalDateTime end);

    List<Venta> findByFechaVentaAfter(LocalDateTime date);

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE v.fechaVenta BETWEEN :start AND :end")
    BigDecimal sumTotalByFechaVentaBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
