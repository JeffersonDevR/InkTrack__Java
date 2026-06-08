package com.adso.inktrack.application.service;

import com.adso.inktrack.application.port.in.SupplierUseCase;
import com.adso.inktrack.application.port.out.SupplierPersistencePort;
import com.adso.inktrack.domain.model.Supplier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SupplierApplicationService implements SupplierUseCase {

    private final SupplierPersistencePort persistencePort;

    public SupplierApplicationService(SupplierPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Optional<Supplier> getById(Long id) {
        return persistencePort.findById(id);
    }

    @Override
    public List<Supplier> getAll() {
        return persistencePort.findAll();
    }

    @Override
    @Transactional
    public Supplier save(Supplier supplier) {
        return persistencePort.save(supplier);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        persistencePort.delete(id);
    }
}
