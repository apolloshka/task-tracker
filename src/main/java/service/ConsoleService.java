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

import static config.ConsoleServiceConfig.getInputService;
import static config.ConsoleServiceConfig.getPrintService;
import static config.RelationServiceConfig.getRelationService;
import static config.UniversalModelServiceConfig.getMap;
import static constants.UpdateElement.*;

public class ConsoleService {
    private static final InputService inputService = getInputService();
    private static final PrintService printService = getPrintService();
    private static final RelationService relationService = getRelationService();
    private static final Map<ModelEnum, UniversalModelService<?>> serviceMap = getMap();
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");
    private static final int EXIT = 0;
    private static final int RELATION = 5;
    private static final int CANCEL_OPERATION = 0;
    private static final String CANCEL = "/cancel";

    public ConsoleService() {
    }

    public void run() {
        validateRelation();
        try {
            while (true) {
                printService.printMenu();
                try {
                    int command = inputService.readInt();
                    if (EXIT == command) {
                        break;
                    }
                    if (RELATION == command) {
                        relationMenu();
                        continue;
                    }
                    if (null == ModelEnum.getEnum(command)) {
                        printService.printMessage(messages.getString("unknown.command"));
                        continue;
                    }
                    elementMenu(ModelEnum.getEnum(command));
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
                int commandElement = inputService.readInt();
                switch (commandElement) {
                    case 0:
                        return;
                    case 1:
                        createElement(model, service.getElement());
                        break;
                    case 2:
                        showAllElements(model);
                        break;
                    case 3:
                        deleteElement(model);
                        break;
                    case 4:
                        updateElement(model);
                        break;
                    case 5:
                        findById(model);
                        break;
                    case 6:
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
                int commandElement = inputService.readInt();
                switch (commandElement) {
                    case 0:
                        return;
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
            Map<Relation, Element> mapElementRelation = relationService.findRelatedElements(relationService.findRelations(element, modelType), element, modelType);
            printService.printElement(element, mapElementRelation, modelType);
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
            if (title.equals(CANCEL)) {
                printService.printMessage(messages.getString("cancel.create"));
                return;
            }
            service.validateTitle(title);
            printService.printEnterDescription();
            String description = inputService.readString();
            if (description.equals(CANCEL)) {
                printService.printMessage(messages.getString("cancel.create"));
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
        printService.printRelationTypes(relationService.getRelationType());
        printService.printEnterRelation();
        String type = inputService.readString();
        if (type.equals(CANCEL)) {
            printService.printMessage(messages.getString("cancel.create"));
            return;
        }
        RelationTypeEnum relationType;
        try {
            relationType = RelationTypeEnum.valueOf(type);
        } catch (IllegalArgumentException e) {
            printService.printMessage(messages.getString("unknown.relation.type"));
            return;
        }
        createRelation(relationType, relationType.getMainModel(), relationType.getSubModel());
    }

    private void deleteElement(ModelEnum modelType) {
        printService.printMessage(messages.getString("element.id.delete"));
        int numId = inputService.readInt();
        if (CANCEL_OPERATION == numId) {
            printService.printMessage(messages.getString("cancel.delete"));
            return;
        }
        try {
            UniversalModelService<?> service = serviceMap.get(modelType);
            Element element = service.findById(numId);
            List<Relation> relations = relationService.findRelations(element, modelType);
            for (Relation relation : relations) {
                boolean isUnLink = relationService.deleteRelation(relation.getId());
                if (isUnLink) {
                    printService.printMessage(messages.getString("success.unlink.relation"));
                }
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
            if (CANCEL_OPERATION == id) {
                printService.printMessage(messages.getString("cancel.update"));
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
            if (value.equals(CANCEL)) {
                printService.printMessage(messages.getString("cancel.update"));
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
            if (CANCEL_OPERATION == numId) {
                printService.printMessage(messages.getString("cancel.delete"));
                return;
            }
            boolean isUnLink = relationService.deleteRelation(numId);
            if (isUnLink) {
                printService.printMessage(messages.getString("success.unlink.relation"));
            }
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
            if (CANCEL_OPERATION == id) {
                printService.printMessage(messages.getString("cancel.search.by.id"));
                return;
            }
            UniversalModelService<?> service = serviceMap.get(modelType);
            Element element = service.findById(id);
            Map<Relation, Element> mapElementRelation = relationService.findRelatedElements(relationService.findRelations(element, modelType), element, modelType);
            printService.printElement(element, mapElementRelation, modelType);
        } catch (ElementNotFoundException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        }
    }

    //TODO неправильная работа метода поиска по названию
    private void findElementsByTitle(ModelEnum modelType) {
        try {
            printService.printMessage(messages.getString("element.title.search"));
            String title = inputService.readString();
            if (title.equals(CANCEL)) {
                printService.printMessage(messages.getString("cancel.search.by.title"));
                return;
            }
            UniversalModelService<?> service = serviceMap.get(modelType);
            List<? extends Element> foundElements = service.findByTitle(title);
            if (foundElements.isEmpty()) {
                printService.printMessage(MessageFormat.format(messages.getString("elements.this.title.not.found"), modelType.getName()));
            } else {
                for (Element element : foundElements) {
                    Map<Relation, Element> mapElementRelation = relationService.findRelatedElements(relationService.findRelations(element, modelType), element, modelType);
                    printService.printElement(element, mapElementRelation, modelType);
                }
            }
        } catch (ElementNotFoundException | InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        }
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
            if (CANCEL_OPERATION == numId) {
                printService.printMessage(messages.getString("cancel.update"));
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
            boolean isUpdate = relationService.updateRelation(numId, newMAIN, newSUB);
            relationService.save();
            if (isUpdate) {
                printService.printMessage(messages.getString("success.link.relation"));
                printService.printMessage(messages.getString("success.update.relation"));
            }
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

    private void createRelation(RelationTypeEnum realtionType, ModelEnum modelTypeMain, ModelEnum modelTypeSub) {
        try {
            UniversalModelService<?> serviceMain = serviceMap.get(modelTypeMain);
            UniversalModelService<?> serviceSub = serviceMap.get(modelTypeSub);
            if (! validateListElements(serviceMain, serviceSub, modelTypeMain, modelTypeSub)) {
                return;
            }
            showAllElements(serviceMain.getModelType());
            printService.printMessage(MessageFormat.format(messages.getString("link.element.mainSub"), modelTypeMain.getName(), modelTypeSub.getName()));
            int idMain = inputService.readInt();
            serviceMain.findById(idMain);
            showAllElements(serviceSub.getModelType());
            printService.printMessage(MessageFormat.format(messages.getString("link.element.subMain"), modelTypeSub.getName(), modelTypeMain.getName(), idMain));
            int idSub = inputService.readInt();
            serviceSub.findById(idSub);
            Relation relation = new Relation(realtionType, idMain, idSub);
            relationService.createRelation(relation);
            printService.printRelatedElement(relation);
        } catch (InvalidJsonException e) {
            printService.printMessage(e.getMessage());
        } catch (IOException e) {
            printService.printMessage(messages.getString("not.success.to.save.relation"));
        }
    }

    private boolean validateListElements(UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub, ModelEnum modelTypeMain, ModelEnum modelTypeSub) {
        if (serviceMain.getAll().isEmpty()) {
            printService.printMessage(MessageFormat.format(messages.getString("empty.elements.list"), modelTypeMain.getName()));
            return false;
        }
        if (serviceSub.getAll().isEmpty()) {
            printService.printMessage(MessageFormat.format(messages.getString("empty.elements.list"), modelTypeSub.getName()));
            return false;
        }
        return true;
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
                if (relationService.linkRelation(relation)) {
                    printService.printMessage(messages.getString("success.link.restore"));
                }
            } catch (ElementNotFoundException | InvalidElementException | InvalidJsonException e) {
                printService.printMessage(MessageFormat.format(messages.getString("not.success.restore.relation"), relation.getId(), e.getMessage()));
            }
        }
    }
}


