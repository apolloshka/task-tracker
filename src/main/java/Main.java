import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import config.ServiceConfig;
import enums.ModelEnum;
import model.Defect;
import model.Feature;
import model.Story;
import model.Task;
import service.*;
import storage.JsonRelationStorage;

import java.io.IOException;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputService inputService = new InputService(scanner);
        ServiceConfig config = new ServiceConfig();
        Map<ModelEnum, UniversalModelService<?>> serviceMap = config.getMap();
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        JsonRelationStorage jsonRelationStorage = new JsonRelationStorage(mapper);
        RelationService relationService = new RelationService(jsonRelationStorage, serviceMap);
        PrintService printService = new PrintService(relationService);
       
        //TODO как определять - элементы какого типа не удалось загрузить и где? в каком сервисе?
        for (UniversalModelService<?> service : serviceMap.values()) {
            try {
                service.load();
            } catch (IOException e) {
                printService.printMessage("Не удалось загрузить элементы из файла");
            }
        }
        try {
            relationService.load();
        } catch (IOException e) {
            printService.printMessage("Не удалось загрузить связи из файла");
        }

        //TODO разобраться, где и когда должны вызываться методы (пока мысль: в конфиг файле но мб он реализован неправильно)
        relationService.restoreRelation(ModelEnum.FEATURE, ModelEnum.STORY);
        relationService.restoreRelation(ModelEnum.STORY, ModelEnum.TASK);
        relationService.restoreRelation(ModelEnum.STORY, ModelEnum.DEFECT);
        relationService.restoreRelation(ModelEnum.TASK, ModelEnum.TASK);
        relationService.restoreRelation(ModelEnum.TASK, ModelEnum.DEFECT);
        ConsoleService consoleService = new ConsoleService(inputService, printService, relationService, serviceMap);
        consoleService.run();
    }
}
