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

class InMemoryAccountRepositoryTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void savesAndFindsByEqualAccountNumber() {
        InMemoryAccountRepository repository = new InMemoryAccountRepository();
        DebitAccount account = new DebitAccount(number(1), "Alice", 1000);

        repository.save(account);

        Optional<BankAccount> found = repository.findById(new AccountNumber("0000000001"));
        assertTrue(found.isPresent());
        assertSame(account, found.orElseThrow());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void missingAccountReturnsEmptyOptional() {
        assertTrue(new InMemoryAccountRepository().findById(number(1)).isEmpty());
    }

    @Test
    void sameIdReplacesAndDeleteRemoves() {
        InMemoryAccountRepository repository = new InMemoryAccountRepository();
        AccountNumber id = number(1);
        DebitAccount oldAccount = new DebitAccount(id, "Alice", 1000);
        DebitAccount newAccount = new DebitAccount(id, "Bob", 2000);

        repository.save(oldAccount);
        repository.save(newAccount);

        assertEquals(1, repository.findAll().size());
        assertSame(newAccount, repository.findById(id).orElseThrow());
        assertTrue(repository.deleteById(id));
        assertFalse(repository.findById(id).isPresent());
    }

    @Test
    void servicesWorkWithInMemoryAdapter() {
        InMemoryAccountRepository repository = new InMemoryAccountRepository();
        AccountService accountService = new AccountService(repository);
        TransferApplicationService transferService = new TransferApplicationService(
                repository, new TransferService(new NoCommission(), message -> {}));
        DebitAccount from = new DebitAccount(number(1), "Alice", 1000);
        DebitAccount to = new DebitAccount(number(2), "Bob", 0);
        accountService.open(from);
        accountService.open(to);

        transferService.transfer(number(1), number(2), 400);

        assertEquals(600, from.getBalance(), 0.0001);
        assertEquals(400, to.getBalance(), 0.0001);
    }
}
