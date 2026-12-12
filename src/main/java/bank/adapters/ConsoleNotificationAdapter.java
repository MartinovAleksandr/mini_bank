package bank.adapters;

import bank.domain.*;
import bank.ports.*;

public class ConsoleNotificationAdapter implements NotificationService {
    @Override
    public void notify(String message) {
        System.out.println(message);
    }
}
