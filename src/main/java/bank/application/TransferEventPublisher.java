package bank.application;

import bank.domain.*;
import bank.ports.*;

import java.util.ArrayList;
import java.util.List;

public class TransferEventPublisher {
    private final List<TransferListener> listeners = new ArrayList<>();

    public void subscribe(TransferListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(TransferListener listener) {
        listeners.remove(listener);
    }

    public void publish(Transaction transaction) {
        for (TransferListener listener : new ArrayList<>(listeners)) {
            listener.onTransferCompleted(transaction);
        }
    }
}
