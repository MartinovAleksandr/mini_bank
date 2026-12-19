package bank.application;

public record TransferResult(long requestId, TransferResultCategory category, String message) {
    public boolean isSuccess() {
        return category == TransferResultCategory.SUCCESS;
    }
}
