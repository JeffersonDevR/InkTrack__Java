package com.adso.inktrack.application.port.in;

import com.adso.inktrack.domain.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductUseCase {
    Optional<Product> getById(Long id);
    List<Product> getAll();
    Product save(Product product);
    void delete(Long id);
}
