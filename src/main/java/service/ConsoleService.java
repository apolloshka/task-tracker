package service;

import enums.ModelEnum;
import enums.RelationTypeEnum;
import exception.InvalidElementException;
import exception.RelationNotFoundException;
import model.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static constants.UpdateElement.*;

public class ConsoleService {
    private final InputService inputService;
    private final PrintService printService;
    private final RelationService relationService;
    private final Map<ModelEnum, UniversalModelService<?>> serviceMap;
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");

    public ConsoleService(InputService inputService,
                          PrintService printService,
                          RelationService relationService,
                          Map<ModelEnum, UniversalModelService<?>> serviceMap) {
        this.inputService = inputService;
        this.printService = printService;
        this.relationService = relationService;
        this.serviceMap = serviceMap;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printService.printMenu();
            int command = inputService.readInt();
            switch (command) {
                case 1: {
                    printService.printTaskMenu();
                    int commandElement = inputService.readInt();
                    switch (commandElement) {
                        case 0:
                            break;
                        case 1:
                            createElement(ModelEnum.TASK, new Task());
                            break;
                        case 2:
                            showAllElements(ModelEnum.TASK);
                            break;
                        case 3:
                            deleteElement(ModelEnum.TASK);
                            break;
                        case 4:
                            updateElement(ModelEnum.TASK);
                            break;
                        case 5:
                            findById(ModelEnum.TASK);
                            break;
                        case 6:
                            findElementsByTitle(ModelEnum.TASK);
                            break;
                        default:
                            printService.printMessage(messages.getString("unknown.command"));
                    }
                    break;
                }
                case 2: {
                    printService.printStoryMenu();
                    int commandElement = inputService.readInt();
                    switch (commandElement) {
                        case 0:
                            break;
                        case 1:
                            createElement(ModelEnum.STORY, new Story());
                            break;
                        case 2:
                            showAllElements(ModelEnum.STORY);
                            break;
                        case 3:
                            deleteElement(ModelEnum.STORY);
                            break;
                        case 4:
                            updateElement(ModelEnum.STORY);
                            break;
                        case 5:
                            findById(ModelEnum.STORY);
                            break;
                        case 6:
                            findElementsByTitle(ModelEnum.STORY);
                            break;
                        default:
                            printService.printMessage(messages.getString("unknown.command"));
                    }
                    break;
                }
                case 3: {
                    printService.printDefectMenu();
                    int commandElement = inputService.readInt();
                    switch (commandElement) {
                        case 0:
                            break;
                        case 1:
                            createElement(ModelEnum.DEFECT, new Defect());
                            break;
                        case 2:
                            showAllElements(ModelEnum.DEFECT);
                            break;
                        case 3:
                            deleteElement(ModelEnum.DEFECT);
                            break;
                        case 4:
                            updateElement(ModelEnum.DEFECT);
                            break;
                        case 5:
                            findById(ModelEnum.DEFECT);
                            break;
                        case 6:
                            findElementsByTitle(ModelEnum.DEFECT);
                            break;
                        default:
                            printService.printMessage(messages.getString("unknown.command"));
                    }
                    break;
                }
                case 4: {
                    printService.printFeatureMenu();
                    int commandElement = inputService.readInt();
                    switch (commandElement) {
                        case 0:
                            break;
                        case 1:
                            createElement(ModelEnum.FEATURE, new Feature());
                            break;
                        case 2:
                            showAllElements(ModelEnum.FEATURE);
                            break;
                        case 3:
                            deleteElement(ModelEnum.FEATURE);
                            break;
                        case 4:
                            updateElement(ModelEnum.FEATURE);
                            break;
                        case 5:
                            findById(ModelEnum.FEATURE);
                            break;
                        case 6:
                            findElementsByTitle(ModelEnum.FEATURE);
                            break;
                        default:
                            printService.printMessage(messages.getString("unknown.command"));
                    }
                    break;
                }
                case 5: {
                    printService.printRelationMenu();
                    int commandElement = inputService.readInt();
                    switch (commandElement) {
                        case 0:
                            break;
                        case 1:
                            createRelation();
                            break;
                        case 2:
                            showAllRelations();
                            break;
                        case 3:
                            deleteRelation();
                            break;
                        case 4:
                            updateRelation();
                            break;
                        default:
                            printService.printMessage(messages.getString("unknown.command"));
                    }
                    break;
                }
                case 0: {
                    running = false;
                    break;
                }
                default: {
                    printService.printMessage(messages.getString("unknown.command"));
                }
            }
        }
    }

    private void showAllElements(ModelEnum modelType) {
        UniversalModelService<?> service = serviceMap.get(modelType);
        printService.printAllElements(service.getAll(), service.getModelType());
    }

    private void showAllRelations() {
        printService.printAllRelations(relationService.getRelations());
    }

    //TODO подумать как реализовать метод без приведения типа
    private <T extends Element> void createElement(ModelEnum modelType, T element) {
        UniversalModelService<T> service = (UniversalModelService<T>) serviceMap.get(modelType);
        printService.printEnterTitle();
        String title = inputService.readString();
        if (title.equals("/cancel")) {
            printService.printMessage("Создание отменено");
            return;
        }
        printService.printEnterDescription();
        String description = inputService.readString();
        if (description.equals("/cancel")) {
            printService.printMessage("Создание отменено");
            return;
        }
        element.setTitle(title);
        element.setDescription(description);
        try {
            service.add(element);
            service.save();
            printService.printMessage(modelType.getName() + " добавлен(-а)");
        } catch (InvalidElementException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage("Не удалось сохранить элемент");
        }
    }

    public void createRelation() {
        printService.printRelationTypes(relationService.getRelationType());
        printService.printEnterRelation();
        String type = inputService.readString();
        if (type.equals("/cancel")) {
            printService.printMessage("Создание связи отменено");
            return;
        }
        switch (type) {
            case "FEATURE_STORY": {
                createRelation(RelationTypeEnum.FEATURE_STORY, ModelEnum.FEATURE, ModelEnum.STORY);
                break;
            }
            case "STORY_TASK": {
                createRelation(RelationTypeEnum.STORY_TASK, ModelEnum.STORY, ModelEnum.TASK);
                break;
            }
            case "STORY_DEFECT": {
                createRelation(RelationTypeEnum.STORY_DEFECT, ModelEnum.STORY, ModelEnum.DEFECT);
                break;
            }
            case "PARENT_TASK": {
                createRelation(RelationTypeEnum.PARENT_TASK, ModelEnum.TASK, ModelEnum.TASK);
                break;
            }
            case "BLOCKS": {
                createRelation(RelationTypeEnum.BLOCKS, ModelEnum.TASK, ModelEnum.TASK);
                break;
            }
            case "RELATED_TO": {
                createRelation(RelationTypeEnum.RELATED_TO, ModelEnum.TASK, ModelEnum.TASK);
                break;
            }
            case "DEFECT_FOUND": {
                createRelation(RelationTypeEnum.DEFECT_FOUND, ModelEnum.TASK, ModelEnum.DEFECT);
                break;
            }
            case "FIXES_DEFECT": {
                createRelation(RelationTypeEnum.FIXES_DEFECT, ModelEnum.DEFECT, ModelEnum.TASK);
                break;
            }
        }
    }

    //TODO добавить switch для определения что выводить в консоли - задача или сторя и тд (вместо элемент) для всех методов
    private void deleteElement(ModelEnum modelType) {
        printService.printMessage(messages.getString("element.id.delete"));
        int numId = inputService.readInt();
        UniversalModelService<?> service = serviceMap.get(modelType);
        try {
            service.delete(numId);
            service.save();
            printService.printMessage("Элемент " + " с id " + numId + " удален(-а)");
        } catch (RuntimeException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage(messages.getString("no.element.to.delete"));
        }
    }

    private void updateElement(ModelEnum modelType) {
        UniversalModelService<?> service = serviceMap.get(modelType);
        if (service.getAll().isEmpty()) {
            printService.printMessage(messages.getString("no.element.to.change"));
            return;
        }
        printService.printAllElements(service.getAll(), service.getModelType());
        printService.printMessage(messages.getString("element.id.update"));
        int id = inputService.readInt();
        printService.printUpdateMenu();
        int command = inputService.readInt();
        if (command != TITLE && command != DESCRIPTION) {
            printService.printMessage(messages.getString("unknown.command"));
            return;
        }
        String value = readUpdateValue(command);
        String newTitle = null;
        String newDescription = null;
        if (command == TITLE) {
            newTitle = value;
        } else {
            newDescription = value;
        }
        try {
            service.update(id, newTitle, newDescription);
            service.save();
            printService.printMessage(messages.getString("update.element"));
        } catch (InvalidElementException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage("Не удалось сохранить изменения");
        }
    }

    private void deleteRelation() {
        List<Relation> allRelations = relationService.getRelations();
        if (allRelations.isEmpty()) {
            printService.printMessage("Связей для удаления нет");
            return;
        }
        printService.printAllRelations(allRelations);
        printService.printMessage(messages.getString("element.id.delete"));
        int numId = inputService.readInt();
        try {
            relationService.deleteRelation(numId);
            relationService.saveRelationToJson(relationService.getRelations());
            printService.printMessage("Связь с Id " + numId + " удалена");
        } catch (RelationNotFoundException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage("Не удалось удалить связь из файла");
        }
    }

    private void findById(ModelEnum modelType) {
        printService.printMessage(messages.getString("element.id.search"));
        int id = inputService.readInt();
        UniversalModelService<?> service = serviceMap.get(modelType);
        Element element = service.findById(id);
        List<Relation> relations = relationService.findRelations(element, modelType);
        printService.printElement(element, relations, modelType);
    }

    private void findElementsByTitle(ModelEnum modelType) {
        printService.printMessage(messages.getString("element.title.search"));
        String title = inputService.readString();
        UniversalModelService<?> service = serviceMap.get(modelType);
        List<? extends Element> foundElements = service.findByTitle(title);
        if (foundElements.isEmpty()) {
            printService.printMessage(messages.getString("elements.this.title.not.found"));
        } else {
            printService.printAllElements(foundElements, modelType);
        }
    }

    private void updateRelation() {
        List<Relation> allRelations = relationService.getRelations();
        if (allRelations.isEmpty()) {
            printService.printMessage(messages.getString("no.relation.to.change"));
            return;
        }
        printService.printAllRelations(allRelations);
        printService.printMessage(messages.getString("element.id.update"));
        int numId = inputService.readInt();
        printService.printUpdateRelationMenu();
        int num = inputService.readInt();
        if (num != MAIN && num != SUB) {
            printService.printMessage("Неизвестный вариант");
            return;
        }
        int value = readUpdateIdValue(num);
        int newMAIN = 0;
        int newSUB = 0;
        if (num == MAIN) {
            newMAIN = value;
        } else {
            newSUB = value;
        }
        try {
            relationService.updateRelation(numId, newMAIN, newSUB);
            relationService.saveRelationToJson(relationService.getRelations());
            printService.printMessage("Связь изменена");
        } catch (RelationNotFoundException | InvalidElementException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage("Не удалось обновить связь в файле");
        }
    }

    private String readUpdateValue(int num) {
        if (num == TITLE) {
            printService.printMessage("Введите новое название:");
            return inputService.readString();
        } else if (num == DESCRIPTION) {
            printService.printMessage("Введите новое описание:");
            return inputService.readString();
        }
        return null;
    }

    private int readUpdateIdValue(int num) {
        if (num == MAIN) {
            printService.printMessage("Введите новый id главного элемента:");
            return inputService.readInt();
        } else if (num == SUB) {
            printService.printMessage("Введите новый id зависимого элемента:");
            return inputService.readInt();
        }
        return 0;
    }

    //TODO пробная реализация через switch, подумать над склонениями!
    // создать метод в RelationService и передавать туда RelationTypeEnum realtionTypeEnum, ModelEnum modelTypeMain, ModelEnum modelTypeSub, idMain и idSub или оставить тут?
    private void createRelation(RelationTypeEnum realtionTypeEnum, ModelEnum modelTypeMain, ModelEnum modelTypeSub) {
        UniversalModelService<?> serviceMain = serviceMap.get(modelTypeMain);
        UniversalModelService<?> serviceSub = serviceMap.get(modelTypeSub);
        printService.printAllElements(serviceMain.getAll(), serviceMain.getModelType());
        System.out.println("Выберите id " + modelTypeMain.getName() + " который(-ую) хотите свзять с " + modelTypeSub.getName() + ": ");
        int idMain = inputService.readInt();
        printService.printAllElements(serviceSub.getAll(), serviceSub.getModelType());
        System.out.println("Выберите id " + modelTypeSub.getName() + " который(-ую) хотите свзять с " + modelTypeMain.getName() + " " + idMain + ": ");
        int idSub = inputService.readInt();
        Relation relation = new Relation(realtionTypeEnum, idMain, idSub);
        switch (realtionTypeEnum) {
            case FEATURE_STORY: {
                Feature elementMian = (Feature) serviceMain.findById(idMain);
                Story elementSub = (Story) serviceSub.findById(idSub);
                elementSub.addRelatedElement(elementSub.getRelatedFeatures(), elementMian);
                elementMian.addRelatedElement(elementMian.getRelatedStories(), elementSub);
                break;
            }
            case STORY_TASK: {
                Story elementMian = (Story) serviceMain.findById(idMain);
                Task elementSub = (Task) serviceSub.findById(idSub);
                elementMian.addRelatedElement(elementMian.getRelatedTasks(), elementSub);
                elementSub.addRelatedElement(elementSub.getRelatedStories(), elementMian);
                break;
            }
            case STORY_DEFECT: {
                Story elementMian = (Story) serviceMain.findById(idMain);
                Defect elementSub = (Defect) serviceSub.findById(idSub);
                elementMian.addRelatedElement(elementMian.getRelatedDefects(), elementSub);
                elementSub.addRelatedElement(elementSub.getRelatedStories(), elementMian);
                break;
            }
            case PARENT_TASK, BLOCKS, RELATED_TO: {
                Task elementMian = (Task) serviceMain.findById(idMain);
                Task elementSub = (Task) serviceSub.findById(idSub);
                elementMian.addRelatedElement(elementMian.getRelatedTasks(), elementSub);
                elementSub.addRelatedElement(elementSub.getRelatedTasks(), elementMian);
                break;
            }
            case DEFECT_FOUND: {
                Task elementMian = (Task) serviceMain.findById(idMain);
                Defect elementSub = (Defect) serviceSub.findById(idSub);
                elementMian.addRelatedElement(elementMian.getRelatedDefects(), elementSub);
                elementSub.addRelatedElement(elementSub.getRelatedTasks(), elementMian);
                break;
            }
            case FIXES_DEFECT: {
                Defect elementMian = (Defect) serviceMain.findById(idMain);
                Task elementSub = (Task) serviceSub.findById(idSub);
                elementMian.addRelatedElement(elementMian.getRelatedTasks(), elementSub);
                elementSub.addRelatedElement(elementSub.getRelatedDefects(), elementMian);
                break;
            }
        }
        saveRelation(relation);
    }

    private void saveRelation(Relation relation) {
        try {
            relationService.addRelation(relation);
            printService.printRelatedElement(relation);
            relationService.saveRelationToJson(relationService.getRelations());
        } catch (IOException e) {
            printService.printMessage("Не удалось сохранить связь в файл");
        }
    }
}


