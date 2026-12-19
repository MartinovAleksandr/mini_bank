package bank.application;

import bank.domain.AccountNumber;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class TransferRequestFactory {
    private TransferRequestFactory() {
    }

    public static List<TransferRequest> mixedBatch(List<AccountNumber> accountNumbers, int count, long seed) {
        if (accountNumbers == null || accountNumbers.size() < 2) {
            throw new IllegalArgumentException("At least two accounts are required");
        }
        if (count < 0) {
            throw new IllegalArgumentException("Count must not be negative");
        }
        Random random = new Random(seed);
        List<TransferRequest> requests = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            requests.add(nextRequest(i, accountNumbers, random));
        }
        return requests;
    }

    private static TransferRequest nextRequest(long id, List<AccountNumber> accountNumbers, Random random) {
        int kind = random.nextInt(10);
        if (kind < 6) {
            AccountNumber from = pick(accountNumbers, random);
            AccountNumber to = pickDifferent(accountNumbers, from, random);
            return new TransferRequest(id, from, to, 1 + random.nextInt(50));
        }
        if (kind == 6) {
            AccountNumber account = pick(accountNumbers, random);
            return new TransferRequest(id, account, account, 10);
        }
        if (kind == 7) {
            AccountNumber from = pick(accountNumbers, random);
            AccountNumber to = pickDifferent(accountNumbers, from, random);
            return new TransferRequest(id, from, to, 50_001);
        }
        if (kind == 8) {
            AccountNumber from = pick(accountNumbers, random);
            AccountNumber to = pickDifferent(accountNumbers, from, random);
            return new TransferRequest(id, from, to, 999_999);
        }
        AccountNumber from = pick(accountNumbers, random);
        AccountNumber missing = new AccountNumber("9999999999");
        return new TransferRequest(id, from, missing, 10);
    }

    private static AccountNumber pick(List<AccountNumber> accountNumbers, Random random) {
        return accountNumbers.get(random.nextInt(accountNumbers.size()));
    }

    private static AccountNumber pickDifferent(List<AccountNumber> accountNumbers, AccountNumber excluded, Random random) {
        AccountNumber candidate = pick(accountNumbers, random);
        while (candidate.equals(excluded)) {
            candidate = pick(accountNumbers, random);
        }
        return candidate;
    }
}
