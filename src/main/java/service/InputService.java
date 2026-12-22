package service;

import java.util.ResourceBundle;
import java.util.Scanner;

public final class InputService {
    private final Scanner scanner = new Scanner(System.in);
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");
    private final PrintService printService = PrintService.getInstance();
    private static final InputService INSTANCE = new InputService();

    private InputService() {
    }

    public static InputService getInstance() {
        return INSTANCE;
    }

    public String readString() {
        return scanner.nextLine();
    }

    public int readInt() {
        while (true) {
            String number = scanner.nextLine();
            if (number.isBlank()) {
                printService.printMessage(messages.getString("unknown.command"));
                continue;
            }
            try {
                int value = Integer.parseInt(number);
                if ((value < 0) || (value == 0 && number.length() > 1)) {
                    printService.printMessage(messages.getString("unknown.command"));
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                printService.printMessage(messages.getString("enter.number"));
            }
        }
    }
}
