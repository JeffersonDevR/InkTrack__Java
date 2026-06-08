package com.adso.inktrack.application.port.in;

import com.adso.inktrack.domain.model.Client;
import java.util.List;
import java.util.Optional;

public interface ClientUseCase {
    Optional<Client> getById(Long id);
    List<Client> getAll();
    Client save(Client client);
    void delete(Long id);
}
