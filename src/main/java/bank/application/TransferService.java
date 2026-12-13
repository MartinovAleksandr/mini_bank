package bank.application;

import bank.annotations.Audited;
import bank.domain.*;
import bank.ports.*;

@Audited
public class TransferService {

    private static final double TRANSFER_LIMIT = 50_000;

    private final CommissionPolicy commissionPolicy;
    private final NotificationService notificationService;
    private final BlockedAccountRegistry blockedAccountRegistry;
    private final TransactionJournal transactionJournal;
    private final TransferEventPublisher eventPublisher;
    private long nextTransactionId = 1;

    public TransferService(CommissionPolicy commissionPolicy,
                           NotificationService notificationService) {
        this(commissionPolicy, notificationService, null, null, null);
    }

    public TransferService(CommissionPolicy commissionPolicy,
                           NotificationService notificationService,
                           BlockedAccountRegistry blockedAccountRegistry) {
        this(commissionPolicy, notificationService, blockedAccountRegistry, null, null);
    }

    public TransferService(CommissionPolicy commissionPolicy,
                           NotificationService notificationService,
                           BlockedAccountRegistry blockedAccountRegistry,
                           TransactionJournal transactionJournal) {
        this(commissionPolicy, notificationService, blockedAccountRegistry, transactionJournal, null);
    }

    public TransferService(CommissionPolicy commissionPolicy,
                           NotificationService notificationService,
                           BlockedAccountRegistry blockedAccountRegistry,
                           TransactionJournal transactionJournal,
                           TransferEventPublisher eventPublisher) {
        this.commissionPolicy = commissionPolicy;
        this.notificationService = notificationService;
        this.blockedAccountRegistry = blockedAccountRegistry;
        this.transactionJournal = transactionJournal;
        this.eventPublisher = eventPublisher;
    }

    public void transfer(BankAccount from, BankAccount to, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (from == to || from.getNumber().equals(to.getNumber())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        if (amount > TRANSFER_LIMIT) {
            throw new TransferLimitExceededException("Transfer limit exceeded");
        }
        if (blockedAccountRegistry != null && blockedAccountRegistry.isBlocked(from.getNumber())) {
            throw new IllegalStateException("Source account is blocked");
        }

        double commission = commissionPolicy.calculate(amount);
        double totalWithdrawal = amount + commission;

        if (from.getNumber().value().compareTo(to.getNumber().value()) < 0) {
            synchronized (from) {
                synchronized (to) {
                    moveMoney(from, to, totalWithdrawal, amount);
                }
            }
        } else {
            synchronized (to) {
                synchronized (from) {
                    moveMoney(from, to, totalWithdrawal, amount);
                }
            }
        }
        if (transactionJournal != null || eventPublisher != null) {
            Transaction transaction = new Transaction(
                    nextTransactionId++,
                    TransactionType.TRANSFER,
                    from.getNumber(),
                    amount,
                    TransactionStatus.SUCCESS);
            if (transactionJournal != null) {
                transactionJournal.add(transaction);
            }
            if (eventPublisher != null) {
                eventPublisher.publish(transaction);
            }
        }
        notificationService.notify("Transfer " + amount + " completed");
    }

    private static void moveMoney(BankAccount from, BankAccount to, double totalWithdrawal, double amount) {
        from.withdraw(totalWithdrawal);
        to.deposit(amount);
    }
}
