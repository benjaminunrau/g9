package py.una.crm.user;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("The email %s is already registered".formatted(email));
    }
}
