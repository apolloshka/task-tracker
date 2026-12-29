import config.UniversalModelServiceConfig;
import enums.ModelEnum;
import exception.InvalidJsonException;
import service.*;

import java.io.IOException;
import java.util.Map;

import static config.RelationServiceConfig.getRelationService;

public class Main {
    public static void main(String[] args) {
        Map<ModelEnum, UniversalModelService<?>> serviceMap = UniversalModelServiceConfig.getMap();
        RelationService relationService = getRelationService();
        PrintService printService = new PrintService();
        InputService inputService = new InputService(printService);
        ConsoleService consoleService = new ConsoleService(inputService, printService, relationService);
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
