package bank.domain;

import java.util.Comparator;
import java.util.List;

public final class BankInvariant {
    private static final double EPSILON = 1e-6;

    private BankInvariant() {
    }

    public static double totalBalance(List<? extends BankAccount> accounts) {
        List<? extends BankAccount> ordered = accounts.stream()
                .sorted(Comparator.comparing(account -> account.getNumber().value()))
                .toList();
        return sumLocked(ordered, 0);
    }

    private static double sumLocked(List<? extends BankAccount> ordered, int index) {
        if (index >= ordered.size()) {
            return 0;
        }
        BankAccount account = ordered.get(index);
        synchronized (account) {
            return account.getBalance() + sumLocked(ordered, index + 1);
        }
    }

    public static boolean isPreserved(double expectedTotal, List<? extends BankAccount> accounts) {
        return Math.abs(expectedTotal - totalBalance(accounts)) < EPSILON;
    }
}
