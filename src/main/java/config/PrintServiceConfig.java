package config;

import service.PrintService;

//TODO необходим ли отдельный конфиг файл для сервиса или объединить с ConsoleServiceConfig?
public class PrintServiceConfig {
    private static final PrintService printService = new PrintService();

    public static PrintService getPrintService() {
        return printService;
    }
}
