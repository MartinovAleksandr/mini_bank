package bank;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferApplicationServiceTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void transfersBetweenAccountNumbers() {
        Repository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        TransferApplicationService service = new TransferApplicationService(
                repository, new TransferService(new NoCommission(), message -> {}));
        DebitAccount from = new DebitAccount(number(1), "Alice", 10_000);
        DebitAccount to = new DebitAccount(number(2), "Bob", 1_000);
        repository.save(from);
        repository.save(to);

        service.transfer(number(1), number(2), 3_000);

        assertEquals(7_000, from.getBalance(), 0.0001);
        assertEquals(4_000, to.getBalance(), 0.0001);
    }

    @Test
    void transferRulesAreUnchanged() {
        Repository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        TransferApplicationService service = new TransferApplicationService(
                repository, new TransferService(new NoCommission(), message -> {}));
        DebitAccount from = new DebitAccount(number(1), "Alice", 1_000);
        DebitAccount to = new DebitAccount(number(2), "Bob", 1_000);
        repository.save(from);
        repository.save(to);

        assertThrows(InsufficientFundsException.class, () -> service.transfer(number(1), number(2), 3_000));
        assertEquals(1_000, from.getBalance(), 0.0001);
        assertEquals(1_000, to.getBalance(), 0.0001);
    }

    @Test
    void serviceIsNotResponsibleForReports() {
        Method[] methods = TransferApplicationService.class.getDeclaredMethods();
        assertFalse(Arrays.stream(methods).anyMatch(m -> Map.class.isAssignableFrom(m.getReturnType())));
    }
}
