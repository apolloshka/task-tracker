package service;

import java.util.ResourceBundle;
import java.util.Scanner;

import static config.PrintServiceConfig.getPrintService;
import static config.ScannerServiceConfig.getScannerService;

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
                return Integer.parseInt(number);
            } catch (NumberFormatException e) {
                printService.printMessage(messages.getString("enter.number"));
            }
        }
    }
}
