package com.adso.inktrack.infrastructure.adapter.out;
import com.adso.inktrack.domain.model.Client;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ClientRepository
                extends JpaRepository<Client, Long>,
                JpaSpecificationExecutor<Client> {

        public List<Client> findByActivo(Boolean activo);

        public List<Client> findByNombre(String nombre);

        public List<Client> findByApellido(String apellido);

        public List<Client> findByEmail(String email);

        public List<Client> findByTelefono(String telefono);

        @org.springframework.data.jpa.repository.Query("SELECT COALESCE(SUM(c.deuda), 0) FROM Client c")
        java.math.BigDecimal sumTotalDeuda();
}
