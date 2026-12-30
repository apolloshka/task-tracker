package service;

import enums.ModelEnum;
import enums.RelationTypeEnum;
import exception.ElementNotFoundException;
import exception.InvalidElementException;
import exception.InvalidJsonException;
import model.Element;
import model.Relation;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.ResourceBundle;

import static config.UniversalModelServiceConfig.getMap;
import static constants.UpdateElement.*;
import static org.apache.commons.lang3.EnumUtils.*;

public final class ConsoleService {
    private final InputService inputService;
    private final PrintService printService;
    private final RelationService relationService;
    private static final Map<ModelEnum, UniversalModelService<?>> serviceMap = getMap();
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");
    private static final int EXIT = 0;
    private static final int CREATE = 1;
    private static final int SHOW_ALL = 2;
    private static final int DELETE = 3;
    private static final int UPDATE = 4;
    private static final int FIND_BY_ID = 5;
    private static final int FIND_BY_TITLE = 6;
    private static final int RELATION = 5;
    private static final int CANCEL_OPERATION = 0;
    private static final String CANCEL = "/cancel";

    public ConsoleService(InputService inputService, PrintService printService, RelationService relationService) {
        this.inputService = inputService;
        this.printService = printService;
        this.relationService = relationService;
    }

    public void run() {
        validateRelation();
        try {
            while (true) {
                printService.printMenu();
                try {
                    int command = inputService.readCommand();
                    if (EXIT == command) {
                        break;
                    }
                    if (RELATION == command) {
                        relationMenu();
                        continue;
                    }
                    ModelEnum model = getFirstEnum(ModelEnum.class, command, ModelEnum :: getCommand, null);
                    if (null == model) {
                        printService.printMessage(messages.getString("unknown.command"));
                        continue;
                    }
                    elementMenu(model);
                } catch (InvalidElementException | ElementNotFoundException e) {
                    printService.printMessage(e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            printService.printMessage(messages.getString("exit"));
        }
    }

    private void elementMenu(ModelEnum model) {
        UniversalModelService<?> service = serviceMap.get(model);
        while (true) {
            printService.printElementMenu(model);
            try {
                int commandElement = inputService.readCommand();
                switch (commandElement) {
                    case EXIT:
                        return;
                    case CREATE:
                        createElement(model, service.getElement());
                        break;
                    case SHOW_ALL:
                        showAllElements(model);
                        break;
                    case DELETE:
                        deleteElement(model);
                        break;
                    case UPDATE:
                        updateElement(model);
                        break;
                    case FIND_BY_ID:
                        findById(model);
                        break;
                    case FIND_BY_TITLE:
                        findElementsByTitle(model);
                        break;
                    default:
                        printService.printMessage(messages.getString("unknown.command"));
                }
            } catch (InvalidElementException | ElementNotFoundException | InvalidJsonException e) {
                printService.printMessage(e.getMessage());
            }
        }
    }

    private void relationMenu() {
        while (true) {
            printService.printRelationMenu();
            try {
                int commandElement = inputService.readCommand();
                switch (commandElement) {
                    case EXIT:
                        return;
                    case CREATE:
                        createRelation();
                        break;
                    case SHOW_ALL:
                        showAllRelations();
                        break;
                    case DELETE:
                        deleteRelation();
                        break;
                    case UPDATE:
                        updateRelation();
                        break;
                    default:
                        printService.printMessage(messages.getString("unknown.command"));
                }
            } catch (InvalidElementException | ElementNotFoundException | InvalidJsonException e) {
                printService.printMessage(e.getMessage());
            }
        }
    }

    private void showAllElements(ModelEnum modelType) {
        UniversalModelService<?> service = serviceMap.get(modelType);
        List<? extends Element> elements = service.getAll();
        if (elements.isEmpty()) {
            printService.printMessage(MessageFormat.format(messages.getString("empty.elements.list"), modelType.getName()));
        }
        for (Element element : elements) {
            Map<Relation, Element> mapElementRelation = relationService.findRelatedElements(element, modelType);
            printService.printElement(element, mapElementRelation, relationService.findRelatedModels(modelType), modelType);
        }
    }

    private void showAllRelations() {
        printService.printAllRelations(relationService.getRelations());
    }

    //TODO подумать как реализовать метод без приведения типа и куда вынести проверку на отмену создания
    private <T extends Element> void createElement(ModelEnum modelType, T element) {
        UniversalModelService<T> service = (UniversalModelService<T>) serviceMap.get(modelType);
        try {
            printService.printEnterTitle();
            String title = inputService.readString();
            if (isCreateCancel(title)) {
                return;
            }
            service.validateTitle(title);
            printService.printEnterDescription();
            String description = inputService.readString();
            if (isCreateCancel(description)) {
                return;
            }
            element.setTitle(title.trim());
            element.setDescription(description.trim());
            service.add(element);
            service.save();
            printService.printMessage(modelType.getName() + " добавлен(-а)");
        } catch (InvalidElementException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage(messages.getString("no.element.to.save"));
        }
    }

    public void createRelation() {
        printService.printRelationTypes(getEnumList(RelationTypeEnum.class));
        printService.printEnterRelation();
        String type = inputService.readString();
        if (isCreateCancel(type)) {
            return;
        }
        RelationTypeEnum relationType = getEnum(RelationTypeEnum.class, type);
        if (null == relationType) {
            printService.printMessage(messages.getString("unknown.relation.type"));
            return;
        }
        createRelation(relationType);
    }

    private boolean isCreateCancel(String value) {
        if (value.equals(CANCEL)) {
            printService.printMessage(messages.getString("cancel.create"));
            return true;
        }
        return false;
    }

    private void deleteElement(ModelEnum modelType) {
        printService.printMessage(messages.getString("element.id.delete"));
        int numId = inputService.readInt();
        if (isDeleteCancel(numId)) {
            return;
        }
        try {
            UniversalModelService<?> service = serviceMap.get(modelType);
            Element element = service.findById(numId);
            List<Relation> relations = relationService.findRelations(element, modelType);
            for (Relation relation : relations) {
                relationService.deleteRelation(relation.getId());
            }
            relationService.save();
            service.delete(numId);
            service.save();
            printService.printMessage(MessageFormat.format(messages.getString("success.element.delete"), modelType.getName(), numId));
        } catch (ElementNotFoundException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage(messages.getString("no.element.to.delete"));
        }
    }

    private boolean isDeleteCancel(int value) {
        if (CANCEL_OPERATION == value) {
            printService.printMessage(messages.getString("cancel.delete"));
            return true;
        }
        return false;
    }

    //TODO вынести валидацию
    private void updateElement(ModelEnum modelType) {
        try {
            UniversalModelService<?> service = serviceMap.get(modelType);
            if (service.getAll().isEmpty()) {
                printService.printMessage(messages.getString("no.element.to.change"));
                return;
            }
            showAllElements(service.getModelType());
            printService.printMessage(messages.getString("element.id.update"));
            int id = inputService.readInt();
            if (isUpdateCancel(id)) {
                return;
            }
            service.findById(id);
            printService.printUpdateMenu();
            int command = inputService.readInt();
            if (TITLE != command && DESCRIPTION != command) {
                printService.printMessage(messages.getString("unknown.command"));
                return;
            }
            String value = readUpdateValue(command);
            if (isUpdateCancel(value)) {
                return;
            }
            String newTitle = null;
            String newDescription = null;
            if (TITLE == command) {
                service.validateTitle(value);
                newTitle = value;
                service.update(id, newTitle, newDescription);
                service.save();
                printService.printMessage(messages.getString("update.title"));
            } else {
                service.validateDescription(value);
                newDescription = value;
                service.update(id, newTitle, newDescription);
                service.save();
                printService.printMessage(messages.getString("update.description"));
            }
        } catch (ElementNotFoundException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage(messages.getString("not.success.to.update"));
        }
    }

    private boolean isUpdateCancel(String value) {
        if (value.equals(CANCEL)) {
            printService.printMessage(messages.getString("cancel.update"));
            return true;
        }
        return false;
    }

    private boolean isUpdateCancel(int value) {
        if (CANCEL_OPERATION == value) {
            printService.printMessage(messages.getString("cancel.update"));
            return true;
        }
        return false;
    }

    private void deleteRelation() {
        List<Relation> allRelations = relationService.getRelations();
        try {
            if (allRelations.isEmpty()) {
                printService.printMessage(messages.getString("no.relations.to.delete"));
                return;
            }
            printService.printAllRelations(allRelations);
            printService.printMessage(messages.getString("relation.id.delete"));
            int numId = inputService.readInt();
            if (isDeleteCancel(numId)) {
                return;
            }
            relationService.deleteRelation(numId);
            relationService.save();
            printService.printMessage(MessageFormat.format(messages.getString("relation.deleted"), numId));
        } catch (ElementNotFoundException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage(messages.getString("not.success.to.delete.relation"));
        }
    }

    private void findById(ModelEnum modelType) {
        try {
            printService.printMessage(messages.getString("element.id.search"));
            int id = inputService.readInt();
            if (isFindByIdCancel(id)) {
                return;
            }
            UniversalModelService<?> service = serviceMap.get(modelType);
            Element element = service.findById(id);
            Map<Relation, Element> mapElementRelation = relationService.findRelatedElements(element, modelType);
            printService.printElement(element, mapElementRelation, relationService.findRelatedModels(modelType), modelType);
        } catch (ElementNotFoundException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        }
    }

    private boolean isFindByIdCancel(int value) {
        if (CANCEL_OPERATION == value) {
            printService.printMessage(messages.getString("cancel.search.by.id"));
            return true;
        }
        return false;
    }

    private void findElementsByTitle(ModelEnum modelType) {
        try {
            printService.printMessage(messages.getString("element.title.search"));
            String title = inputService.readString();
            if (isFindByTitleCancel(title)) {
                return;
            }
            UniversalModelService<?> service = serviceMap.get(modelType);
            List<? extends Element> foundElements = service.findByTitle(title);
            if (foundElements.isEmpty()) {
                printService.printMessage(MessageFormat.format(messages.getString("elements.this.title.not.found"), modelType.getName()));
            } else {
                for (Element element : foundElements) {
                    Map<Relation, Element> mapElementRelation = relationService.findRelatedElements(element, modelType);
                    printService.printElement(element, mapElementRelation, relationService.findRelatedModels(modelType), modelType);
                }
            }
        } catch (ElementNotFoundException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        }
    }

    private boolean isFindByTitleCancel(String value) {
        if (value.equals(CANCEL)) {
            printService.printMessage(messages.getString("cancel.search.by.title"));
            return true;
        }
        return false;
    }

    private void updateRelation() {
        try {
            List<Relation> allRelations = relationService.getRelations();
            if (allRelations.isEmpty()) {
                printService.printMessage(messages.getString("no.relation.to.change"));
                return;
            }
            printService.printAllRelations(allRelations);
            printService.printMessage(messages.getString("relation.update"));
            int numId = inputService.readInt();
            if (isUpdateCancel(numId)) {
                return;
            }
            relationService.findRelationById(numId);
            printService.printUpdateRelationMenu();
            int num = inputService.readInt();
            if (MAIN != num && SUB != num) {
                printService.printMessage(messages.getString("unknown.command"));
                return;
            }
            int value = readUpdateIdValue(num);
            int newMAIN = 0;
            int newSUB = 0;
            if (MAIN == num) {
                newMAIN = value;
            } else {
                newSUB = value;
            }
            relationService.updateRelation(numId, newMAIN, newSUB);
            relationService.save();
            printService.printMessage(messages.getString("success.update.relation"));
        } catch (ElementNotFoundException | InvalidElementException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage(messages.getString("not.success.to.update.relation"));
        }
    }

    private String readUpdateValue(int num) {
        if (TITLE == num) {
            printService.printMessage(messages.getString("new.title"));
        } else if (DESCRIPTION == num) {
            printService.printMessage(messages.getString("new.description"));
        }
        return inputService.readString();
    }

    private int readUpdateIdValue(int num) {
        if (MAIN == num) {
            printService.printMessage(messages.getString("main.element.id"));
        } else if (SUB == num) {
            printService.printMessage(messages.getString("sub.element.id"));
        }
        return inputService.readInt();
    }

    private void createRelation(RelationTypeEnum relationType) {
        try {
            ModelEnum modelTypeMain = relationType.getMainModel();
            ModelEnum modelTypeSub = relationType.getSubModel();
            UniversalModelService<?> serviceMain = serviceMap.get(modelTypeMain);
            UniversalModelService<?> serviceSub = serviceMap.get(modelTypeSub);
            showAllElements(serviceMain.getModelType());
            printService.printMessage(MessageFormat.format(messages.getString("link.element.mainSub"), modelTypeMain.getName(), modelTypeSub.getName()));
            int idMain = inputService.readInt();
            serviceMain.findById(idMain);
            showAllElements(serviceSub.getModelType());
            printService.printMessage(MessageFormat.format(messages.getString("link.element.subMain"), modelTypeSub.getName(), modelTypeMain.getName(), idMain));
            int idSub = inputService.readInt();
            serviceSub.findById(idSub);
            Relation relation = new Relation(relationType, idMain, idSub);
            relationService.createRelation(relation);
            printService.printRelatedElement(relation);
        } catch (InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage(messages.getString("not.success.to.save.relation"));
        }
    }

    private void validateRelation() {
        List<Relation> relations;
        try {
            relations = relationService.getRelations();
        } catch (InvalidJsonException e) {
            return;
        }
        for (Relation relation : relations) {
            try {
                relationService.validateRelationEndpoints(relation.getType(), relation.getMainId(), relation.getSubId());
            } catch (ElementNotFoundException | InvalidElementException | InvalidJsonException e) {
                printService.printMessage(MessageFormat.format(messages.getString("not.success.restore.relation"), relation.getId(), e.getMessage()));
            }
        }
    }
}


