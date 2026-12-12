package bank;

import bank.adapters.*;
import bank.application.*;
import bank.domain.*;
import bank.ports.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferEventPublisherTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void notifiesAllSubscribers() {
        TransferEventPublisher publisher = new TransferEventPublisher();
        List<Transaction> first = new ArrayList<>();
        List<Transaction> second = new ArrayList<>();
        publisher.subscribe(first::add);
        publisher.subscribe(second::add);
        Transaction tx = new Transaction(1L, TransactionType.TRANSFER, number(1), 100, TransactionStatus.SUCCESS);

        publisher.publish(tx);

        assertEquals(List.of(tx), first);
        assertEquals(List.of(tx), second);
    }

    @Test
    void transferPublishesCompletedTransaction() {
        TransferEventPublisher publisher = new TransferEventPublisher();
        List<Transaction> events = new ArrayList<>();
        publisher.subscribe(events::add);
        TransferService service = new TransferService(
                new NoCommission(), message -> {}, null, null, publisher);
        DebitAccount from = new DebitAccount(number(1), "Alice", 1000);
        DebitAccount to = new DebitAccount(number(2), "Bob", 0);

        service.transfer(from, to, 100);

        assertEquals(1, events.size());
        assertEquals(TransactionStatus.SUCCESS, events.get(0).status());
        assertEquals(number(1), events.get(0).account());
    }

    @Test
    void failedTransferDoesNotPublish() {
        TransferEventPublisher publisher = new TransferEventPublisher();
        List<Transaction> events = new ArrayList<>();
        publisher.subscribe(events::add);
        TransferService service = new TransferService(
                new NoCommission(), message -> {}, null, null, publisher);
        DebitAccount from = new DebitAccount(number(1), "Alice", 10);
        DebitAccount to = new DebitAccount(number(2), "Bob", 0);

        assertThrows(InsufficientFundsException.class, () -> service.transfer(from, to, 100));
        assertTrue(events.isEmpty());
    }
}
