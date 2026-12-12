package bank;

import bank.adapters.*;
import bank.application.*;
import bank.domain.*;
import bank.ports.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationDecoratorTest {

    @Test
    void decoratorsComposeWithoutChangingService() {
        List<String> messages = new ArrayList<>();
        CountingNotificationDecorator counting = new CountingNotificationDecorator(messages::add);
        PrefixNotificationDecorator prefix = new PrefixNotificationDecorator(counting, "[BANK] ");
        NotificationService notification = new LoggingNotificationDecorator(prefix);

        notification.notify("Transfer completed");
        notification.notify("Transfer completed");

        assertEquals(2, counting.getCount());
        assertEquals(List.of("[BANK] Transfer completed", "[BANK] Transfer completed"), messages);
    }

    @Test
    void transferUsesDecoratedNotification() {
        List<String> messages = new ArrayList<>();
        CountingNotificationDecorator counting = new CountingNotificationDecorator(messages::add);
        TransferService service = new TransferService(new NoCommission(), counting);
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Alice", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Bob", 0);

        service.transfer(from, to, 100);

        assertEquals(1, counting.getCount());
        assertEquals(1, messages.size());
    }
}
