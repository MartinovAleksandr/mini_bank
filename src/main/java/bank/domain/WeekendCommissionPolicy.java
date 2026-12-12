package bank.domain;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;

public final class WeekendCommissionPolicy implements CommissionPolicy {
    private final Clock clock;
    private final double weekendRate;
    private final CommissionPolicy weekdayPolicy;

    public WeekendCommissionPolicy(Clock clock, double weekendRate, CommissionPolicy weekdayPolicy) {
        this.clock = clock;
        this.weekendRate = weekendRate;
        this.weekdayPolicy = weekdayPolicy;
    }

    @Override
    public double calculate(double amount) {
        DayOfWeek day = LocalDate.now(clock).getDayOfWeek();
        boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
        return weekend ? amount * weekendRate : weekdayPolicy.calculate(amount);
    }
}
