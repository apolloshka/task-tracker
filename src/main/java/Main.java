import config.ConsoleServiceConfig;
import config.UniversalModelServiceConfig;
import enums.ModelEnum;
import exception.InvalidJsonException;
import service.PrintService;
import service.RelationService;
import service.UniversalModelService;

import java.io.IOException;
import java.util.Map;

import static config.ConsoleServiceConfig.getPrintService;
import static config.RelationServiceConfig.getRelationService;

public class Main {
    public static void main(String[] args) {
        Map<ModelEnum, UniversalModelService<?>> serviceMap = UniversalModelServiceConfig.getMap();
        final RelationService relationService = getRelationService();
        final PrintService printService = getPrintService();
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
        ConsoleServiceConfig.getConsoleService().run();
    }
}
