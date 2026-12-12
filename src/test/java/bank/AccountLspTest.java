package bank;

import bank.domain.AccountNumber;
import bank.domain.BankAccount;
import bank.domain.CreditAccount;
import bank.domain.DebitAccount;
import bank.domain.InsufficientFundsException;
import bank.domain.SavingsAccount;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountLspTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void allSubtypesCanBeUsedAsBankAccount() {
        List<BankAccount> accounts = List.of(
                new DebitAccount(number(1), "Debit", 100),
                new SavingsAccount(number(2), "Savings", 2000, 1000),
                new CreditAccount(number(3), "Credit", 0, 500)
        );

        for (BankAccount account : accounts) {
            account.deposit(50);
        }

        assertEquals(150, accounts.get(0).getBalance(), 0.0001);
        assertEquals(2050, accounts.get(1).getBalance(), 0.0001);
        assertEquals(50, accounts.get(2).getBalance(), 0.0001);
    }

    @Test
    void withdrawKeepsPromiseOfSubtypeWithoutUnsupportedOperation() {
        BankAccount debit = new DebitAccount(number(1), "Debit", 100);
        BankAccount savings = new SavingsAccount(number(2), "Savings", 2000, 1000);
        BankAccount credit = new CreditAccount(number(3), "Credit", 0, 500);

        assertThrows(InsufficientFundsException.class, () -> debit.withdraw(101));
        assertThrows(InsufficientFundsException.class, () -> savings.withdraw(1001));
        credit.withdraw(500);

        assertEquals(100, debit.getBalance(), 0.0001);
        assertEquals(2000, savings.getBalance(), 0.0001);
        assertEquals(-500, credit.getBalance(), 0.0001);
    }

    @Test
    void subtypesDoNotChangeMeaningOfWithdraw() {
        List<BankAccount> accounts = List.of(
                new DebitAccount(number(1), "Debit", 100),
                new SavingsAccount(number(2), "Savings", 2000, 1000),
                new CreditAccount(number(3), "Credit", 0, 500)
        );

        accounts.forEach(account -> account.withdraw(50));

        assertEquals(50, accounts.get(0).getBalance(), 0.0001);
        assertEquals(1950, accounts.get(1).getBalance(), 0.0001);
        assertEquals(-50, accounts.get(2).getBalance(), 0.0001);
    }
}
