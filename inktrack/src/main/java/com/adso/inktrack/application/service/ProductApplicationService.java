package com.adso.inktrack.application.service;

import com.adso.inktrack.application.port.in.ProductUseCase;
import com.adso.inktrack.application.port.out.ProductPersistencePort;
import com.adso.inktrack.domain.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProductApplicationService implements ProductUseCase {

    private final ProductPersistencePort persistencePort;

    public ProductApplicationService(ProductPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Optional<Product> getById(Long id) {
        return persistencePort.findById(id);
    }

    @Override
    public List<Product> getAll() {
        return persistencePort.findAll();
    }

    @Override
    @Transactional
    public Product save(Product product) {
        return persistencePort.save(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        persistencePort.delete(id);
    }
}
