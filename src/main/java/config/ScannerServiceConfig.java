package config;

import java.util.Scanner;

//TODO необходим ли отдельный конфиг файл для сервиса или объединить с ConsoleServiceConfig?

public class ScannerServiceConfig {
    private static final Scanner scannerService = new Scanner(System.in);

    public static Scanner getScannerService() {
        return scannerService;
    }
}
