package com.adso.inktrack.application.service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.adso.inktrack.domain.model.Venta;
import com.adso.inktrack.infrastructure.adapter.out.VentaRepository;

@Service
public class VentaService {

    private final VentaRepository repository;
    private final com.adso.inktrack.infrastructure.adapter.out.ClientRepository clientRepository;
    private final com.adso.inktrack.infrastructure.adapter.out.ProductoRepository productoRepository;

    public VentaService(VentaRepository repository,
            com.adso.inktrack.infrastructure.adapter.out.ClientRepository clientRepository,
            com.adso.inktrack.infrastructure.adapter.out.ProductoRepository productoRepository) {
        this.repository = repository;
        this.clientRepository = clientRepository;
        this.productoRepository = productoRepository;
    }

    public Optional<Venta> get(Long id) {
        return repository.findById(id);
    }

    @org.springframework.transaction.annotation.Transactional
    public Venta update(Venta entity) {
        // Update stock
        com.adso.inktrack.domain.model.Producto producto = entity.getProducto();
        if (producto.getStock() < entity.getCantidad()) {
            throw new RuntimeException("No hay suficiente stock para el producto: " + producto.getNombre());
        }
        producto.setStock(producto.getStock() - entity.getCantidad());
        productoRepository.save(producto);

        // Handle Fiado
        if (entity.getMetodoPago() == com.adso.inktrack.domain.model.MetodoPago.FIADO) {
            com.adso.inktrack.domain.model.Client client = entity.getCliente();
            if (client != null) {
                client.setFiado(true);
                client.setDeuda(client.getDeuda().add(entity.getTotal()));
                clientRepository.save(client);
            }
        }

        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Page<Venta> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Venta> list(Pageable pageable, Specification<Venta> filter) {
        return repository.findAll(filter, pageable);
    }

    public int count() {
        return (int) repository.count();
    }

    public List<Venta> getVentasHoy() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        return repository.findByFechaVentaBetween(startOfDay, endOfDay);
    }

    public BigDecimal getTotalVentasHoy() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        return repository.sumTotalByFechaVentaBetween(startOfDay, endOfDay);
    }

    public List<Venta> getVentasUltimos30Dias() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        return repository.findByFechaVentaAfter(thirtyDaysAgo);
    }

    public List<Venta> getVentasPorRango(LocalDateTime inicio, LocalDateTime fin) {
        return repository.findByFechaVentaBetween(inicio, fin);
    }
}
