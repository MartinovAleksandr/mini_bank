package bank;

import bank.domain.AccountNumber;
import bank.domain.BankAccount;
import bank.domain.CreditAccount;
import bank.domain.DebitAccount;
import bank.domain.Transaction;
import bank.domain.TransactionStatus;
import bank.domain.TransactionType;
import bank.dto.AccountDto;
import bank.dto.TransactionDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DtoMappingTest {

    @Test
    void mapsAccountToDto() {
        BankAccount account = new DebitAccount(new AccountNumber("0000000001"), "Alice", 1000);

        AccountDto dto = AccountDto.fromDomain(account);

        assertEquals("0000000001", dto.number());
        assertEquals("Alice", dto.owner());
        assertEquals(1000, dto.balance(), 0.0001);
        assertEquals("DebitAccount", dto.type());
    }

    @Test
    void mapsTransactionToDto() {
        Transaction transaction = new Transaction(
                7L, TransactionType.TRANSFER, new AccountNumber("0000000002"), 250, TransactionStatus.SUCCESS);

        TransactionDto dto = TransactionDto.fromDomain(transaction);

        assertEquals(7L, dto.id());
        assertEquals("0000000002", dto.from());
        assertEquals("", dto.to());
        assertEquals(250, dto.amount(), 0.0001);
        assertEquals("SUCCESS", dto.status());
    }

    @Test
    void dtoDoesNotExposeDomainType() {
        BankAccount account = new CreditAccount(new AccountNumber("0000000003"), "Bob", 50, 1000);

        AccountDto dto = AccountDto.fromDomain(account);

        assertEquals("CreditAccount", dto.type());
        assertEquals(50, dto.balance(), 0.0001);
    }
}
