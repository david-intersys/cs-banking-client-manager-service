package com.banking.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Client Model Tests")
class ClientTest {

    private Client client;

    @BeforeEach
    void setUp() {
        client = new Client(
            "John Doe",
            "john.doe@example.com",
            AccountType.SAVINGS,
            5000
        );
    }

    @Test
    @DisplayName("Should create a client with all fields")
    void testClientConstructor() {
        assertEquals("John Doe", client.getName());
        assertEquals("john.doe@example.com", client.getEmail());
        assertEquals(AccountType.SAVINGS, client.getAccountType());
        assertEquals(5000, client.getBalance());
    }

    @Test
    @DisplayName("Should create a default client with no-arg constructor")
    void testClientDefaultConstructor() {
        Client defaultClient = new Client();
        assertNull(defaultClient.getId());
        assertNull(defaultClient.getName());
        assertNull(defaultClient.getEmail());
        assertNull(defaultClient.getAccountType());
        assertNull(defaultClient.getBalance());
    }

    @Test
    @DisplayName("Should set and get ID")
    void testSetAndGetId() {
        client.setId(1L);
        assertEquals(1L, client.getId());
    }

    @Test
    @DisplayName("Should set and get name")
    void testSetAndGetName() {
        client.setName("Jane Doe");
        assertEquals("Jane Doe", client.getName());
    }

    @Test
    @DisplayName("Should set and get email")
    void testSetAndGetEmail() {
        client.setEmail("jane@example.com");
        assertEquals("jane@example.com", client.getEmail());
    }

    @Test
    @DisplayName("Should set and get account type")
    void testSetAndGetAccountType() {
        client.setAccountType(AccountType.CHECKING);
        assertEquals(AccountType.CHECKING, client.getAccountType());
    }

    @Test
    @DisplayName("Should set and get balance")
    void testSetAndGetBalance() {
        client.setBalance(10000);
        assertEquals(10000, client.getBalance());
    }

    @Test
    @DisplayName("Should handle balance of zero")
    void testZeroBalance() {
        client.setBalance(0);
        assertEquals(0, client.getBalance());
    }

    @Test
    @DisplayName("Should handle negative balance in setter")
    void testNegativeBalance() {
        client.setBalance(-1000);
        assertEquals(-1000, client.getBalance());
    }

    @Test
    @DisplayName("Should have correct table name annotation")
    void testClientTableAnnotation() {
        assertTrue(Client.class.isAnnotationPresent(jakarta.persistence.Table.class));
        jakarta.persistence.Table tableAnnotation = Client.class.getAnnotation(jakarta.persistence.Table.class);
        assertEquals("clients", tableAnnotation.name());
    }

    @Test
    @DisplayName("Should have entity annotation")
    void testClientEntityAnnotation() {
        assertTrue(Client.class.isAnnotationPresent(jakarta.persistence.Entity.class));
    }

    @Test
    @DisplayName("Should support account type change")
    void testAccountTypeChange() {
        assertEquals(AccountType.SAVINGS, client.getAccountType());
        client.setAccountType(AccountType.CHECKING);
        assertEquals(AccountType.CHECKING, client.getAccountType());
        client.setAccountType(AccountType.SAVINGS);
        assertEquals(AccountType.SAVINGS, client.getAccountType());
    }

    @Test
    @DisplayName("Should handle multiple updates to same client")
    void testMultipleUpdates() {
        client.setName("Updated Name 1");
        assertEquals("Updated Name 1", client.getName());

        client.setName("Updated Name 2");
        assertEquals("Updated Name 2", client.getName());

        client.setEmail("new@example.com");
        assertEquals("new@example.com", client.getEmail());
    }

    @Test
    @DisplayName("Should preserve values after multiple getters")
    void testValuePreservationAfterGetters() {
        String originalName = client.getName();
        client.getName();
        client.getName();
        assertEquals(originalName, client.getName());
    }
}


