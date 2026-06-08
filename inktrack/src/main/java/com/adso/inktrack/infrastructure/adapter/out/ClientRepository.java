package com.adso.inktrack.infrastructure.adapter.out;

import com.adso.inktrack.domain.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long>, JpaSpecificationExecutor<Client> {

    @Query("SELECT COALESCE(SUM(c.debt), 0) FROM Client c")
    BigDecimal sumTotalDebt();
}
