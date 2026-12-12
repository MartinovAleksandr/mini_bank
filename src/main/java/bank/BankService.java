package bank;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Predicate;

public class BankService {
    private final AccountRepository accounts;
    private final AccountService accountService;
    private final TransferApplicationService transferApplicationService;
    private final BlockedAccountRegistry blockedAccountRegistry;

    public BankService(Repository<AccountNumber, BankAccount> accounts, TransferService transferService) {
        this(new RepositoryAccountAdapter(accounts), transferService, null);
    }

    public BankService(Repository<AccountNumber, BankAccount> accounts, TransferService transferService,
                       BlockedAccountRegistry blockedAccountRegistry) {
        this(new RepositoryAccountAdapter(accounts), transferService, blockedAccountRegistry);
    }

    public BankService(AccountRepository accounts, TransferService transferService) {
        this(accounts, transferService, null);
    }

    public BankService(AccountRepository accounts, TransferService transferService,
                       BlockedAccountRegistry blockedAccountRegistry) {
        this.accounts = accounts;
        this.accountService = new AccountService(accounts);
        this.transferApplicationService = new TransferApplicationService(accounts, transferService);
        this.blockedAccountRegistry = blockedAccountRegistry;
    }

    public void openAccount(BankAccount account) {
        accountService.open(account);
    }

    public BankAccount findAccount(AccountNumber number) {
        return accounts.findById(number)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + number));
    }

    public boolean closeAccount(AccountNumber number) {
        return accountService.close(number);
    }

    public void transfer(AccountNumber fromNumber, AccountNumber toNumber, double amount) {
        transferApplicationService.transfer(fromNumber, toNumber, amount);
    }

    public List<BankAccount> findAccounts(Predicate<? super BankAccount> condition) {
        return CollectionFunctions.filter(accounts.findAll(), condition);
    }

    public List<BankAccount> sortedAccounts(Comparator<? super BankAccount> comparator) {
        List<BankAccount> result = new ArrayList<>(accounts.findAll());
        result.sort(comparator);
        return result;
    }

    public List<BankAccount> findRichAccounts(double minBalance) {
        return accounts.findAll().stream()
                .filter(a -> a.getBalance() >= minBalance)
                .toList();
    }

    public List<BankAccount> findDebitAccounts() {
        return accounts.findAll().stream()
                .filter(DebitAccount.class::isInstance)
                .toList();
    }

    public List<BankAccount> findAccountsByOwner(String owner) {
        return accounts.findAll().stream()
                .filter(a -> a.getOwner().equals(owner))
                .toList();
    }

    public List<AccountSummary> getAccountSummaries() {
        return accounts.findAll().stream()
                .map(this::toSummary)
                .toList();
    }

    public List<BankAccount> richestFirst() {
        return accounts.findAll().stream()
                .sorted(Comparator.comparingDouble(BankAccount::getBalance).reversed())
                .toList();
    }

    public List<BankAccount> sortedByNumber() {
        return accounts.findAll().stream()
                .sorted(Comparator.comparing(a -> a.getId().value()))
                .toList();
    }

    public List<BankAccount> sortedByTypeThenBalance() {
        return accounts.findAll().stream()
                .sorted(Comparator.comparing((BankAccount a) -> a.getClass().getSimpleName())
                        .thenComparingDouble(BankAccount::getBalance))
                .toList();
    }

    public List<BankAccount> sortedByOwnerThenNumber() {
        return accounts.findAll().stream()
                .sorted(Comparator.comparing(BankAccount::getOwner)
                        .thenComparing(a -> a.getId().value()))
                .toList();
    }

    public boolean hasBlockedAccounts() {
        if (blockedAccountRegistry == null) {
            return false;
        }
        return accounts.findAll().stream()
                .anyMatch(a -> blockedAccountRegistry.isBlocked(a.getId()));
    }

    public boolean allAccountsPositive() {
        return accounts.findAll().stream()
                .allMatch(a -> a.getBalance() > 0);
    }

    public boolean noCreditAccounts() {
        return accounts.findAll().stream()
                .noneMatch(CreditAccount.class::isInstance);
    }

    public Optional<BankAccount> findFirstRichAccount(double minBalance) {
        return accounts.findAll().stream()
                .filter(a -> a.getBalance() >= minBalance)
                .findFirst();
    }

    public double totalBalance() {
        return accounts.findAll().stream()
                .mapToDouble(BankAccount::getBalance)
                .sum();
    }

    public OptionalDouble averageBalance() {
        return accounts.findAll().stream()
                .mapToDouble(BankAccount::getBalance)
                .average();
    }

    public Optional<BankAccount> richestAccount() {
        return accounts.findAll().stream()
                .max(Comparator.comparingDouble(BankAccount::getBalance));
    }

    private AccountSummary toSummary(BankAccount account) {
        return new AccountSummary(account.getId(), account.getClass().getSimpleName(), account.getBalance());
    }
}
