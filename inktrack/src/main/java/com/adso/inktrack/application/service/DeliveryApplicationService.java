package com.adso.inktrack.application.service;

import com.adso.inktrack.application.port.in.DeliveryUseCase;
import com.adso.inktrack.application.port.out.DeliveryPersistencePort;
import com.adso.inktrack.domain.model.Delivery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DeliveryApplicationService implements DeliveryUseCase {

    private final DeliveryPersistencePort persistencePort;

    public DeliveryApplicationService(DeliveryPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Optional<Delivery> getById(Long id) {
        return persistencePort.findById(id);
    }

    @Override
    public List<Delivery> getAll() {
        return persistencePort.findAll();
    }

    @Override
    @Transactional
    public Delivery save(Delivery delivery) {
        return persistencePort.save(delivery);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        persistencePort.delete(id);
    }

    public List<Delivery> getUpcomingDeliveries() {
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        return persistencePort.findAll().stream()
                .filter(d -> d.getExpectedDate() != null && 
                            !d.getExpectedDate().isBefore(today) && 
                            !d.getExpectedDate().isAfter(nextWeek) &&
                            d.getStatus() == Delivery.DeliveryStatus.PENDING)
                .collect(Collectors.toList());
    }
}
