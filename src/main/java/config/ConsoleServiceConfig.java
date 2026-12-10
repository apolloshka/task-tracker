package config;

import service.ConsoleService;

public class ConsoleServiceConfig {
    private static final ConsoleService consoleService = new ConsoleService();

    public static ConsoleService getConsoleService() {
        return consoleService;
    }
}
