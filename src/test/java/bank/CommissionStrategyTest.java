package bank;

import bank.adapters.*;
import bank.application.*;
import bank.domain.*;
import bank.ports.*;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommissionStrategyTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void vipCommission() {
        assertEquals(20, new VipCommissionPolicy().calculate(10_000), 0.0001);
    }

    @Test
    void fixedCommission() {
        assertEquals(150, new FixedCommissionPolicy(150).calculate(10_000), 0.0001);
    }

    @Test
    void progressiveCommission() {
        ProgressiveCommissionPolicy policy = new ProgressiveCommissionPolicy();
        assertEquals(0, policy.calculate(100_000), 0.0001);
        assertEquals(1_000, policy.calculate(200_000), 0.0001);
        assertEquals(5_500, policy.calculate(600_000), 0.0001);
    }

    @Test
    void weekendCommissionUsesClock() {
        Instant saturday = Instant.parse("2026-11-07T12:00:00Z");
        Instant monday = Instant.parse("2026-11-09T12:00:00Z");
        CommissionPolicy weekday = new FixedCommissionPolicy(10);
        CommissionPolicy weekendPolicy = new WeekendCommissionPolicy(
                Clock.fixed(saturday, ZoneOffset.UTC), 0.02, weekday);
        CommissionPolicy weekdayPolicy = new WeekendCommissionPolicy(
                Clock.fixed(monday, ZoneOffset.UTC), 0.02, weekday);

        assertEquals(200, weekendPolicy.calculate(10_000), 0.0001);
        assertEquals(10, weekdayPolicy.calculate(10_000), 0.0001);
    }

    @Test
    void transferServiceUsesNewPoliciesWithoutChanges() {
        DebitAccount from = new DebitAccount(number(1), "Alice", 10_000);
        DebitAccount to = new DebitAccount(number(2), "Bob", 0);
        TransferService service = new TransferService(new FixedCommissionPolicy(100), message -> {});

        service.transfer(from, to, 1_000);

        assertEquals(8_900, from.getBalance(), 0.0001);
        assertEquals(1_000, to.getBalance(), 0.0001);
    }
}
