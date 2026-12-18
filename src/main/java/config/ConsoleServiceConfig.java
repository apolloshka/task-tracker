package config;

import service.ConsoleService;
import service.InputService;
import service.PrintService;

import java.util.Scanner;

public final class ConsoleServiceConfig {
    private static final Scanner scannerService = new Scanner(System.in);
    private static final PrintService printService = new PrintService();
    private static final InputService inputService = new InputService();
    private static final ConsoleService consoleService = new ConsoleService();

    private ConsoleServiceConfig() {
    }

    public static ConsoleService getConsoleService() {
        return consoleService;
    }

    public static PrintService getPrintService() {
        return printService;
    }

    public static InputService getInputService() {
        return inputService;
    }

    public static Scanner getScannerService() {
        return scannerService;
    }
}
