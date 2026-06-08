package com.adso.inktrack.application.service;

import com.adso.inktrack.application.port.in.ClientUseCase;
import com.adso.inktrack.application.port.out.ClientPersistencePort;
import com.adso.inktrack.domain.model.Client;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ClientApplicationService implements ClientUseCase {

    private final ClientPersistencePort persistencePort;

    public ClientApplicationService(ClientPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Optional<Client> getById(Long id) {
        return persistencePort.findById(id);
    }

    @Override
    public List<Client> getAll() {
        return persistencePort.findAll();
    }

    @Override
    @Transactional
    public Client save(Client client) {
        return persistencePort.save(client);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        persistencePort.delete(id);
    }

    public BigDecimal getTotalDebt() {
        return persistencePort.sumTotalDebt();
    }
}
