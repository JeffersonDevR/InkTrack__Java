package com.adso.inktrack.application.port.in;

import com.adso.inktrack.domain.model.Supplier;
import java.util.List;
import java.util.Optional;

public interface SupplierUseCase {
    Optional<Supplier> getById(Long id);
    List<Supplier> getAll();
    Supplier save(Supplier supplier);
    void delete(Long id);
}
