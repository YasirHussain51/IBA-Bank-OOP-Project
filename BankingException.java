public class BankingException extends Exception {

    // Enum to identify which kind of banking error occurred
    public enum ErrorType {
        INSUFFICIENT_BALANCE,
        INVALID_AMOUNT,
        ACCOUNT_NOT_FOUND,
        ACCOUNT_ALREADY_EXISTS,
        INVALID_INPUT
    }

    private final ErrorType errorType;

    public BankingException(ErrorType errorType, String msg) {
        super(msg);
        this.errorType = errorType;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    // ── Static factory methods (mirrors the old individual constructors) ──

    public static BankingException insufficientBalance(String msg) {
        return new BankingException(ErrorType.INSUFFICIENT_BALANCE, msg);
    }

    public static BankingException invalidAmount(String msg) {
        return new BankingException(ErrorType.INVALID_AMOUNT, msg);
    }

    public static BankingException accountNotFound(String msg) {
        return new BankingException(ErrorType.ACCOUNT_NOT_FOUND, msg);
    }

    public static BankingException accountAlreadyExists(String msg) {
        return new BankingException(ErrorType.ACCOUNT_ALREADY_EXISTS, msg);
    }

    public static BankingException invalidInput(String msg) {
        return new BankingException(ErrorType.INVALID_INPUT, msg);
    }
}
