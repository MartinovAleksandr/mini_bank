package bank;

import bank.adapters.*;
import bank.application.*;
import bank.domain.*;
import bank.ports.*;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountServiceTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void accountServiceWorksWithoutTransferService() {
        Repository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        AccountService service = new AccountService(new RepositoryAccountAdapter(repository));
        DebitAccount account = new DebitAccount(number(1), "Alice", 1000);

        service.open(account);

        Optional<BankAccount> found = service.find(number(1));
        assertTrue(found.isPresent());
        assertSame(account, found.orElseThrow());

        assertTrue(service.close(number(1)));
        assertFalse(service.find(number(1)).isPresent());
    }

    @Test
    void findMissingAccountReturnsEmptyOptional() {
        AccountService service = new AccountService(new RepositoryAccountAdapter(new InMemoryRepository<>()));

        assertTrue(service.find(number(9)).isEmpty());
    }

    @Test
    void reopeningSameIdReplacesAccount() {
        Repository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        AccountService service = new AccountService(new RepositoryAccountAdapter(repository));
        AccountNumber id = number(1);
        DebitAccount oldAccount = new DebitAccount(id, "Alice", 1000);
        DebitAccount newAccount = new DebitAccount(id, "Bob", 2000);

        service.open(oldAccount);
        service.open(newAccount);

        assertEquals(1, repository.size());
        assertSame(newAccount, service.find(id).orElseThrow());
    }
}
