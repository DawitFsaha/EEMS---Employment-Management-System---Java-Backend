package service;

import model.Client;
import repository.ClientRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClientService {
    
    private final ClientRepository clientRepository;

    public ClientService() {
        this.clientRepository = new ClientRepository();
    }

    public Client createClient(Client client) throws SQLException {
        if (client.getName() == null || client.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Client name cannot be empty");
        }
        if (client.getContactPersonName() == null || client.getContactPersonName().trim().isEmpty()) {
            throw new IllegalArgumentException("Contact person name cannot be empty");
        }

        return clientRepository.create(client);
    }

    public Client getClientById(int clientId) throws SQLException {
        Optional<Client> clientOpt = clientRepository.findById(clientId);
        if (!clientOpt.isPresent()) {
            throw new IllegalArgumentException("Client not found with ID: " + clientId);
        }
        return clientOpt.get();
    }

    public List<Client> getAllClients() throws SQLException {
        return clientRepository.findAll();
    }

    public boolean updateClient(Client client) throws SQLException {
        if (client.getClientId() <= 0) {
            throw new IllegalArgumentException("Invalid client ID");
        }
        
        Optional<Client> existingClientOpt = clientRepository.findById(client.getClientId());
        if (!existingClientOpt.isPresent()) {
            throw new IllegalArgumentException("Client not found with ID: " + client.getClientId());
        }
        
        return clientRepository.update(client);
    }

    public boolean deleteClient(int clientId) throws SQLException {
        Optional<Client> clientOpt = clientRepository.findById(clientId);
        if (!clientOpt.isPresent()) {
            throw new IllegalArgumentException("Client not found with ID: " + clientId);
        }
        
        return clientRepository.delete(clientId);
    }

    public List<Client> findClientsByUpcomingProjectDeadline(int daysUntilDeadline) throws SQLException {
        if (daysUntilDeadline < 0) {
            throw new IllegalArgumentException("Days until deadline cannot be negative");
        }

        return clientRepository.findByUpcomingProjectDeadline(daysUntilDeadline);
    }

}