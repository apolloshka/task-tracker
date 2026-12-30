package service;

import exception.InvalidElementException;

import java.util.ResourceBundle;
import java.util.Scanner;

public final class InputService {
    private final Scanner scanner = new Scanner(System.in);
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");
    private final PrintService printService;

    public InputService(PrintService printService) {
        this.printService = printService;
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

    public int readCommand() {
        String command = scanner.nextLine();
        if (command.isBlank() || (command.length() > 1 && command.startsWith("0"))) {
            throw new InvalidElementException(messages.getString("unknown.command"));
        }
        try {
            return Integer.parseInt(command);
        } catch (NumberFormatException e) {
            throw new InvalidElementException(messages.getString("enter.number"));
        }
    }
}
