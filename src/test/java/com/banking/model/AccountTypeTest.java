package com.banking.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AccountType Enum Tests")
class AccountTypeTest {

    @Test
    @DisplayName("Should have SAVINGS account type")
    void testSavingsAccountType() {
        assertNotNull(AccountType.SAVINGS);
        assertEquals("SAVINGS", AccountType.SAVINGS.name());
    }

    @Test
    @DisplayName("Should have CHECKING account type")
    void testCheckingAccountType() {
        assertNotNull(AccountType.CHECKING);
        assertEquals("CHECKING", AccountType.CHECKING.name());
    }

    @Test
    @DisplayName("Should have exactly two account types")
    void testAccountTypeValues() {
        AccountType[] types = AccountType.values();
        assertEquals(2, types.length);
    }

    @Test
    @DisplayName("Should be able to get AccountType by name")
    void testGetAccountTypeByName() {
        AccountType savings = AccountType.valueOf("SAVINGS");
        assertEquals(AccountType.SAVINGS, savings);

        AccountType checking = AccountType.valueOf("CHECKING");
        assertEquals(AccountType.CHECKING, checking);
    }

    @Test
    @DisplayName("Should throw exception for invalid account type name")
    void testInvalidAccountTypeName() {
        assertThrows(IllegalArgumentException.class, () -> {
            AccountType.valueOf("INVALID");
        });
    }

    @Test
    @DisplayName("Should be comparable")
    void testAccountTypeComparison() {
        assertNotEquals(AccountType.SAVINGS, AccountType.CHECKING);
        assertEquals(AccountType.SAVINGS, AccountType.SAVINGS);
    }
}

