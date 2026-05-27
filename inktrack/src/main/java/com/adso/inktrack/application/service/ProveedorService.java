package com.adso.inktrack.application.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.adso.inktrack.domain.model.Proveedor;
import com.adso.inktrack.infrastructure.adapter.out.ProveedorRepository;

@Service
public class ProveedorService {

    private final ProveedorRepository repository;

    public ProveedorService(ProveedorRepository repository) {
        this.repository = repository;
    }

    public Optional<Proveedor> get(Long id) {
        return repository.findById(id);
    }

    public Proveedor update(Proveedor entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Page<Proveedor> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Proveedor> list(Pageable pageable, Specification<Proveedor> filter) {
        return repository.findAll(filter, pageable);
    }

    public int count() {
        return (int) repository.count();
    }

    public List<Proveedor> getProveedoresActivos() {
        return repository.findByActivoTrue();
    }

    public List<Proveedor> searchProveedores(String nombre) {
        return repository.findByNombreContainingIgnoreCase(nombre);
    }
}
