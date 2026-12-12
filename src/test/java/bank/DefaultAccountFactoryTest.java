package bank;

import bank.adapters.*;
import bank.application.*;
import bank.domain.*;
import bank.ports.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAccountFactoryTest {

    private static final AccountNumber NUMBER = new AccountNumber("0000000001");

    @Test
    void createsDebitAccount() {
        BankAccount account = new DefaultAccountFactory().create(AccountType.DEBIT, NUMBER, "Alice", 500);

        assertInstanceOf(DebitAccount.class, account);
        assertEquals(500, account.getBalance(), 0.0001);
    }

    @Test
    void createsSavingsAccountWithMinimumBalance() {
        BankAccount account = new DefaultAccountFactory().create(AccountType.SAVINGS, NUMBER, "Alice", 5000);

        assertInstanceOf(SavingsAccount.class, account);
        account.withdraw(4000);
        assertEquals(1000, account.getBalance(), 0.0001);
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(1));
    }

    @Test
    void createsCreditAccountWithLimit() {
        BankAccount account = new DefaultAccountFactory().create(AccountType.CREDIT, NUMBER, "Alice", 0);

        assertInstanceOf(CreditAccount.class, account);
        account.withdraw(50_000);
        assertEquals(-50_000, account.getBalance(), 0.0001);
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(1));
    }
}
