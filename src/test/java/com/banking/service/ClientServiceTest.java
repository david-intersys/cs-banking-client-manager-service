package com.banking.service;

import com.banking.model.AccountType;
import com.banking.model.Client;
import com.banking.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("ClientService Tests")
class ClientServiceTest {

    @Autowired
    private ClientService clientService;

    @Autowired
    private ClientRepository clientRepository;

    private Client testClient;

    @BeforeEach
    void setUp() {
        // Clear repository before each test
        clientRepository.deleteAll();

        // Create test client
        testClient = new Client(
            "John Doe",
            "john.doe@example.com",
            AccountType.SAVINGS,
            5000
        );
    }

    @Test
    @DisplayName("Should create a new client successfully")
    void testCreateClient() {
        // Act
        Client createdClient = clientService.createClient(testClient);

        // Assert
        assertNotNull(createdClient.getId());
        assertEquals("John Doe", createdClient.getName());
        assertEquals("john.doe@example.com", createdClient.getEmail());
        assertEquals(AccountType.SAVINGS, createdClient.getAccountType());
        assertEquals(5000, createdClient.getBalance());
    }

    @Test
    @DisplayName("Should retrieve all clients")
    void testGetAllClients() {
        // Arrange
        Client client1 = clientService.createClient(testClient);
        Client client2 = clientService.createClient(
            new Client("Jane Smith", "jane@example.com", AccountType.CHECKING, 10000)
        );

        // Act
        List<Client> clients = clientService.getAllClients();

        // Assert
        assertEquals(2, clients.size());
        assertTrue(clients.stream().anyMatch(c -> c.getId().equals(client1.getId())));
        assertTrue(clients.stream().anyMatch(c -> c.getId().equals(client2.getId())));
    }

    @Test
    @DisplayName("Should retrieve client by ID")
    void testGetClientById() {
        // Arrange
        Client createdClient = clientService.createClient(testClient);

        // Act
        Optional<Client> retrievedClient = clientService.getClientById(createdClient.getId());

        // Assert
        assertTrue(retrievedClient.isPresent());
        assertEquals(createdClient.getId(), retrievedClient.get().getId());
        assertEquals("John Doe", retrievedClient.get().getName());
    }

    @Test
    @DisplayName("Should return empty when client not found")
    void testGetClientByIdNotFound() {
        // Act
        Optional<Client> client = clientService.getClientById(99999L);

        // Assert
        assertTrue(client.isEmpty());
    }

    @Test
    @DisplayName("Should update an existing client")
    void testUpdateClient() {
        // Arrange
        Client createdClient = clientService.createClient(testClient);
        Client updatedData = new Client(
            "John Updated",
            "john.updated@example.com",
            AccountType.CHECKING,
            7500
        );

        // Act
        Optional<Client> result = clientService.updateClient(createdClient.getId(), updatedData);

        // Assert
        assertTrue(result.isPresent());
        Client updated = result.get();
        assertEquals("John Updated", updated.getName());
        assertEquals("john.updated@example.com", updated.getEmail());
        assertEquals(AccountType.CHECKING, updated.getAccountType());
        assertEquals(7500, updated.getBalance());
    }

    @Test
    @DisplayName("Should return empty when updating non-existent client")
    void testUpdateClientNotFound() {
        // Act
        Optional<Client> result = clientService.updateClient(99999L, testClient);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should delete an existing client")
    void testDeleteClient() {
        // Arrange
        Client createdClient = clientService.createClient(testClient);
        Long clientId = createdClient.getId();

        // Act
        boolean result = clientService.deleteClient(clientId);

        // Assert
        assertTrue(result);
        assertTrue(clientService.getClientById(clientId).isEmpty());
    }

    @Test
    @DisplayName("Should return false when deleting non-existent client")
    void testDeleteClientNotFound() {
        // Act
        boolean result = clientService.deleteClient(99999L);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Should get empty list when no clients exist")
    void testGetAllClientsEmpty() {
        // Act
        List<Client> clients = clientService.getAllClients();

        // Assert
        assertTrue(clients.isEmpty());
    }

    @Test
    @DisplayName("Should update only specific fields of a client")
    void testUpdateClientPartialUpdate() {
        // Arrange
        Client createdClient = clientService.createClient(testClient);
        Client updateData = new Client(
            "Same Name",
            "different@example.com",
            AccountType.CHECKING,
            3000
        );

        // Act
        Optional<Client> result = clientService.updateClient(createdClient.getId(), updateData);

        // Assert
        assertTrue(result.isPresent());
        Client updated = result.get();
        assertEquals("Same Name", updated.getName());
        assertEquals("different@example.com", updated.getEmail());
    }

    @Test
    @DisplayName("Should handle multiple clients with different account types")
    void testMultipleClientsWithDifferentAccountTypes() {
        // Arrange & Act
        Client savingsClient = clientService.createClient(
            new Client("Saver", "saver@example.com", AccountType.SAVINGS, 5000)
        );
        Client checkingClient = clientService.createClient(
            new Client("Checker", "checker@example.com", AccountType.CHECKING, 2000)
        );

        // Assert
        List<Client> clients = clientService.getAllClients();
        assertEquals(2, clients.size());
        assertEquals(1, clients.stream().filter(c -> c.getAccountType() == AccountType.SAVINGS).count());
        assertEquals(1, clients.stream().filter(c -> c.getAccountType() == AccountType.CHECKING).count());
    }

    @Test
    @DisplayName("Should preserve data types for numeric fields")
    void testNumericFieldsPreservation() {
        // Arrange & Act
        Client createdClient = clientService.createClient(testClient);

        // Assert
        Optional<Client> retrieved = clientService.getClientById(createdClient.getId());
        assertTrue(retrieved.isPresent());
        assertInstanceOf(Integer.class, retrieved.get().getBalance());
        assertEquals(5000, retrieved.get().getBalance());
    }
}

