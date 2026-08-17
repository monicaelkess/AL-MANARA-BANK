public class TransactionResult {
    private final boolean success;
    private final String message;

    public TransactionResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static TransactionResult ok(String message) {
        return new TransactionResult(true, message);
    }

    public static TransactionResult fail(String message) {
        return new TransactionResult(false, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
