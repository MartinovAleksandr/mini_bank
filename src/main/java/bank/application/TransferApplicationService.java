package bank.application;

import bank.domain.*;
import bank.ports.*;

public class TransferApplicationService {
    private final AccountRepository accounts;
    private final TransferService transferService;

    public TransferApplicationService(AccountRepository accounts, TransferService transferService) {
        this.accounts = accounts;
        this.transferService = transferService;
    }

    public void transfer(AccountNumber fromNumber, AccountNumber toNumber, double amount) {
        BankAccount from = accounts.findById(fromNumber)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + fromNumber));
        BankAccount to = accounts.findById(toNumber)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + toNumber));
        transferService.transfer(from, to, amount);
    }
}
