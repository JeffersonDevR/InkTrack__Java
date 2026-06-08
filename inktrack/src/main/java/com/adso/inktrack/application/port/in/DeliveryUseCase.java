package com.adso.inktrack.application.port.in;

import com.adso.inktrack.domain.model.Delivery;
import java.util.List;
import java.util.Optional;

public interface DeliveryUseCase {
    Optional<Delivery> getById(Long id);
    List<Delivery> getAll();
    Delivery save(Delivery delivery);
    void delete(Long id);
}
