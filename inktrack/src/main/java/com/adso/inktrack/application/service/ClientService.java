package com.adso.inktrack.application.service;

import com.adso.inktrack.domain.model.Client;
import com.adso.inktrack.infrastructure.adapter.out.ClientRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public Optional<Client> get(Long id) {
        return repository.findById(id);
    }

    public Client save(Client entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<Client> findAll() {
        return repository.findAll();
    }

    public Page<Client> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Client> list(Pageable pageable, Specification<Client> filter) {
        return repository.findAll(filter, pageable);
    }

    public int count() {
        return (int) repository.count();
    }

    public java.math.BigDecimal getTotalDeuda() {
        java.math.BigDecimal total = repository.sumTotalDeuda();
        return total != null ? total : java.math.BigDecimal.ZERO;
    }

}
