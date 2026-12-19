package bank.application;

public enum ExecutionMode {
    SINGLE,
    FIXED,
    CACHED;

    public static ExecutionMode from(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Mode is required");
        }
        return switch (value.trim().toLowerCase()) {
            case "single" -> SINGLE;
            case "fixed" -> FIXED;
            case "cached" -> CACHED;
            default -> throw new IllegalArgumentException("Unknown mode: " + value);
        };
    }
}
