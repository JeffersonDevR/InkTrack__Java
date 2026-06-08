package com.adso.inktrack.application.service;

import com.adso.inktrack.application.port.in.SaleUseCase;
import com.adso.inktrack.application.port.out.SalePersistencePort;
import com.adso.inktrack.application.port.out.ProductPersistencePort;
import com.adso.inktrack.application.port.out.ClientPersistencePort;
import com.adso.inktrack.domain.model.Sale;
import com.adso.inktrack.domain.model.Product;
import com.adso.inktrack.domain.model.Client;
import com.adso.inktrack.domain.model.PaymentMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Service
public class SaleApplicationService implements SaleUseCase {

    private final SalePersistencePort salePersistencePort;
    private final ProductPersistencePort productPersistencePort;
    private final ClientPersistencePort clientPersistencePort;

    public SaleApplicationService(SalePersistencePort salePersistencePort, 
                                ProductPersistencePort productPersistencePort,
                                ClientPersistencePort clientPersistencePort) {
        this.salePersistencePort = salePersistencePort;
        this.productPersistencePort = productPersistencePort;
        this.clientPersistencePort = clientPersistencePort;
    }

    @Override
    public Optional<Sale> getById(Long id) {
        return salePersistencePort.findById(id);
    }

    @Override
    public List<Sale> getAll() {
        return salePersistencePort.findAll();
    }

    @Override
    @Transactional
    public Sale registerSale(Sale sale) {
        // 1. Validate and update Product stock
        Product product = sale.getProduct();
        if (!product.hasStock(sale.getQuantity())) {
            throw new RuntimeException("Insufficient stock for " + product.getName());
        }
        product.discountStock(sale.getQuantity());
        productPersistencePort.save(product);

        // 2. Calculate total
        sale.calculateTotal();

        // 3. If payment is CREDIT (FIADO), update Client debt
        if (sale.getPaymentMethod() == PaymentMethod.FIADO && sale.getClient() != null) {
            Client client = sale.getClient();
            client.addDebt(sale.getTotal());
            clientPersistencePort.save(client);
        }

        return salePersistencePort.save(sale);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        salePersistencePort.delete(id);
    }

    public List<Sale> getSalesByRange(LocalDateTime start, LocalDateTime end) {
        return salePersistencePort.findByDateRange(start, end);
    }

    public List<Sale> getSalesLast30Days() {
        LocalDateTime start = LocalDateTime.now().minusDays(30);
        LocalDateTime end = LocalDateTime.now();
        return salePersistencePort.findByDateRange(start, end);
    }

    public BigDecimal getTotalSalesToday() {
        LocalDateTime start = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        BigDecimal total = salePersistencePort.sumTotalByDateRange(start, end);
        return total != null ? total : BigDecimal.ZERO;
    }
}
