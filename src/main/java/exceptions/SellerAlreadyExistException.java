package exceptions;

public class SellerAlreadyExistException extends Exception {
    private static final long serialVersionUID = 1L;

    public SellerAlreadyExistException() {
        super();
    }

    public SellerAlreadyExistException(String s) {
        super(s);
    }
}