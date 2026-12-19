package bank.application;

import bank.domain.AccountNumber;

public record TransferRequest(long id, AccountNumber from, AccountNumber to, double amount, long processingDelayMillis) {
    public TransferRequest(long id, AccountNumber from, AccountNumber to, double amount) {
        this(id, from, to, amount, 0);
    }
}
