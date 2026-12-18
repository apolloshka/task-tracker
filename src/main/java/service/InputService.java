package service;

import java.util.ResourceBundle;
import java.util.Scanner;

import static config.ConsoleServiceConfig.getPrintService;
import static config.ConsoleServiceConfig.getScannerService;

public class InputService {
    private static final Scanner scanner = getScannerService();
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");
    private static final PrintService printService = getPrintService();

    public InputService() {
        ;
    }

    public String readString() {
        return scanner.nextLine();
    }

    public int readInt() {
        while (true) {
            String number = scanner.nextLine();
            try {
                if (number.isBlank()) {
                    printService.printMessage(messages.getString("unknown.command"));
                    continue;
                }
                if ((Integer.parseInt(number) < 0) || (Integer.parseInt(number) == 0 && number.length() > 1)) {
                    printService.printMessage(messages.getString("unknown.command"));
                    continue;
                }
                return Integer.parseInt(number);
            } catch (NumberFormatException e) {
                printService.printMessage(messages.getString("enter.number"));
            }
        }
    }
}
