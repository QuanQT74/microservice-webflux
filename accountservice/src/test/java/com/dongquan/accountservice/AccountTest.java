package com.dongquan.accountservice;

import com.dongquan.accountservice.data.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
public class AccountTest {
    @Test
    void constructorSetsAccountFields() {
        Account account = new Account(
                "account-1", "test@example.com", "VND", 200.0, 25.0
        );

        assertEquals("account-1", account.getId());
        assertEquals("test@example.com", account.getEmail());
        assertEquals("VND", account.getCurrency());
        assertEquals(200.0, account.getBalance());
        assertEquals(25.0, account.getReverver());
    }
}
