package exception;

public class ElementNotFoundException extends RuntimeException {
    public ElementNotFoundException(String name, int id) {
        super(name + " с id = " + id + " не найден(-а)");
    }
}
