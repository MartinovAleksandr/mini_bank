package bank.ports;

import bank.domain.*;

public interface TransferListener {
    void onTransferCompleted(Transaction transaction);
}
