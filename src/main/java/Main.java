import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import config.ConsoleServiceConfig;
import config.UniversalModelServiceConfig;
import enums.ModelEnum;
import service.PrintService;
import service.RelationService;
import service.UniversalModelService;

import java.io.IOException;
import java.util.Map;

import static config.PrintServiceConfig.getPrintService;
import static config.RelationServiceConfig.getRelationService;

public class Main {
    public static void main(String[] args) {
        Map<ModelEnum, UniversalModelService<?>> serviceMap = UniversalModelServiceConfig.getMap();
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        final RelationService relationService = getRelationService();
        final PrintService printService = getPrintService();
        for (UniversalModelService<?> service : serviceMap.values()) {
            try {
                service.load();
            } catch (IOException e) {
                printService.printMessage("Не удалось загрузить" + service.getModelType().getName() + "из файла");
            }
        }
        try {
            relationService.load();
            relationService.restoreAllRelations();
        } catch (IOException e) {
            printService.printMessage("Не удалось загрузить связи из файла");
        }
        ConsoleServiceConfig.getConsoleService().run();
    }
}
