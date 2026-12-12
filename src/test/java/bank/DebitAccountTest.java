package bank;

import bank.adapters.*;
import bank.application.*;
import bank.domain.*;
import bank.ports.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DebitAccountTest {

    private static final double DELTA = 0.0001;

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void initialBalanceIsPreserved() {
        DebitAccount account = new DebitAccount(number(1), "Ivan", 1_000);

        assertEquals(1_000, account.getBalance(), DELTA);
    }

    @Test
    void depositIncreasesBalance() {
        DebitAccount account = new DebitAccount(number(1), "Ivan", 1_000);

        account.deposit(500);

        assertEquals(1_500, account.getBalance(), DELTA);
    }

    @Test
    void zeroDepositThrowsException() {
        DebitAccount account = new DebitAccount(number(1), "Ivan", 1_000);

        assertThrows(IllegalArgumentException.class, () -> account.deposit(0));
        assertEquals(1_000, account.getBalance(), DELTA);
    }

    @Test
    void negativeDepositThrowsException() {
        DebitAccount account = new DebitAccount(number(1), "Ivan", 1_000);

        assertThrows(IllegalArgumentException.class, () -> account.deposit(-100));
        assertEquals(1_000, account.getBalance(), DELTA);
    }

    @Test
    void withdrawDecreasesBalance() {
        DebitAccount account = new DebitAccount(number(1), "Ivan", 1_000);

        account.withdraw(300);

        assertEquals(700, account.getBalance(), DELTA);
    }

    @Test
    void cannotWithdrawMoreThanBalance() {
        DebitAccount account = new DebitAccount(number(1), "Ivan", 1_000);

        assertThrows(InsufficientFundsException.class, () -> account.withdraw(1_500));
        assertEquals(1_000, account.getBalance(), DELTA);
    }

    @Test
    void zeroWithdrawalThrowsException() {
        DebitAccount account = new DebitAccount(number(1), "Ivan", 1_000);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(0));
        assertEquals(1_000, account.getBalance(), DELTA);
    }

    @Test
    void negativeWithdrawalThrowsException() {
        DebitAccount account = new DebitAccount(number(1), "Ivan", 1_000);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(-100));
        assertEquals(1_000, account.getBalance(), DELTA);
    }
}
