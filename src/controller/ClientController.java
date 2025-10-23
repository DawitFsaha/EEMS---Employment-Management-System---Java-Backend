package controller;

import model.Client;
import service.ClientService;

import java.sql.SQLException;
import java.util.List;

public class ClientController {
    
    private final ClientService clientService;

    public ClientController() {
        this.clientService = new ClientService();
    }

    public Client createClient(Client client) throws SQLException {
        return clientService.createClient(client);
    }

    public Client getClientById(int clientId) throws SQLException {
        return clientService.getClientById(clientId);
    }

    public List<Client> getAllClients() throws SQLException {
        return clientService.getAllClients();
    }

    public boolean updateClient(Client client) throws SQLException {
        return clientService.updateClient(client);
    }

    public boolean deleteClient(int clientId) throws SQLException {
        return clientService.deleteClient(clientId);
    }

    public List<Client> findClientsByUpcomingProjectDeadline(int daysUntilDeadline) throws SQLException {
        return clientService.findClientsByUpcomingProjectDeadline(daysUntilDeadline);
    }
}