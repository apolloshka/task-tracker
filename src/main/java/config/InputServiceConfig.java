package config;

import service.InputService;

//TODO необходим ли отдельный конфиг файл для сервиса или объединить с ConsoleServiceConfig?
public class InputServiceConfig {
    private static final InputService inputService = new InputService();

    public static InputService getInputService() {
        return inputService;
    }
}
