package africa.estore.markethub.exception;

public class ProductNotFoundException extends ResourceNotFoundException {
    public ProductNotFoundException(String id) {
        super("Product not found with id: " + id);
    }
}
