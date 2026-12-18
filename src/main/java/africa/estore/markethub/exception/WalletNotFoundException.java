package africa.estore.markethub.exception;

public class WalletNotFoundException extends ResourceNotFoundException {
    public WalletNotFoundException(String message) {
        super(message);
    }
}
