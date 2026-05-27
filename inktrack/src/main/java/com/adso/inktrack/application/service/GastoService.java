package com.adso.inktrack.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.adso.inktrack.domain.model.Gasto;
import com.adso.inktrack.infrastructure.adapter.out.GastoRepository;

@Service
public class GastoService {

    private final GastoRepository repository;

    public GastoService(GastoRepository repository) {
        this.repository = repository;
    }

    public Optional<Gasto> get(Long id) {
        return repository.findById(id);
    }

    public Gasto update(Gasto entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Page<Gasto> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Gasto> list(Pageable pageable, Specification<Gasto> filter) {
        return repository.findAll(filter, pageable);
    }

    public int count() {
        return (int) repository.count();
    }

    public List<Gasto> getGastosHoy() {
        LocalDate today = LocalDate.now();
        return repository.findByFechaBetween(today, today);
    }

    public BigDecimal getTotalGastosHoy() {
        LocalDate today = LocalDate.now();
        return repository.sumMontoByFechaBetween(today, today);
    }

    public List<Gasto> getGastosPorRango(LocalDate inicio, LocalDate fin) {
        return repository.findByFechaBetween(inicio, fin);
    }
}
