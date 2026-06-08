package com.adso.inktrack.application.port.in;

import com.adso.inktrack.domain.model.Sale;
import java.util.List;
import java.util.Optional;

public interface SaleUseCase {
    Optional<Sale> getById(Long id);
    List<Sale> getAll();
    Sale registerSale(Sale sale);
    void delete(Long id);
}
