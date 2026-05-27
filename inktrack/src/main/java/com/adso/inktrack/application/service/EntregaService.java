package com.adso.inktrack.application.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.adso.inktrack.domain.model.Entrega;
import com.adso.inktrack.infrastructure.adapter.out.EntregaRepository;

@Service
public class EntregaService {

    private final EntregaRepository repository;

    public EntregaService(EntregaRepository repository) {
        this.repository = repository;
    }

    public Optional<Entrega> get(Long id) {
        return repository.findById(id);
    }

    public Entrega update(Entrega entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Page<Entrega> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Entrega> list(Pageable pageable, Specification<Entrega> filter) {
        return repository.findAll(filter, pageable);
    }

    public int count() {
        return (int) repository.count();
    }

    public List<Entrega> getEntregasPendientes() {
        return repository.findByEstado(Entrega.EstadoEntrega.PENDIENTE);
    }

    public List<Entrega> getProximasEntregas() {
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        return repository.findByEstadoAndFechaEsperadaBetween(
                Entrega.EstadoEntrega.PENDIENTE,
                today,
                nextWeek);
    }
}
