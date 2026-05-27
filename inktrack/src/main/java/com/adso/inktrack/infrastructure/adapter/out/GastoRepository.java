package com.adso.inktrack.infrastructure.adapter.out;
import com.adso.inktrack.domain.model.Gasto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GastoRepository extends JpaRepository<Gasto, Long>, JpaSpecificationExecutor<Gasto> {

    List<Gasto> findByFechaBetween(LocalDate start, LocalDate end);

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g WHERE g.fecha BETWEEN :start AND :end")
    BigDecimal sumMontoByFechaBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
