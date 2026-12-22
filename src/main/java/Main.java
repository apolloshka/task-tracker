import config.UniversalModelServiceConfig;
import enums.ModelEnum;
import exception.InvalidJsonException;
import service.ConsoleService;
import service.PrintService;
import service.RelationService;
import service.UniversalModelService;

import java.io.IOException;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Map<ModelEnum, UniversalModelService<?>> serviceMap = UniversalModelServiceConfig.getMap();
        RelationService relationService = RelationService.getInstance();
        PrintService printService = PrintService.getInstance();
        ConsoleService consoleService = ConsoleService.getInstance();
        for (UniversalModelService<?> service : serviceMap.values()) {
            try {
                service.load();
            } catch (InvalidJsonException e) {
                printService.printMessage(e.getMessage());
            } catch (IOException e) {
                printService.printMessage("Не удалось загрузить " + service.getModelType().getName() + " из файла");
            }
        }
        try {
            relationService.load();
        } catch (InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage("Не удалось загрузить связи из файла");
        }
        consoleService.run();
    }
}
