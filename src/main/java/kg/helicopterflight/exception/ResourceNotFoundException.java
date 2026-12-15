package kg.helicopterflight.exception;

public class ResourceNotFoundException extends AppException {

    public ResourceNotFoundException(String entity, Long id) {
        super(entity + " with id " + id + " was not found.");
    }
}
