package service;

import enums.ModelEnum;
import enums.RelationTypeEnum;
import model.Element;
import model.Relation;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static constants.UpdateElement.*;

public class PrintService {
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");

    public void printMenu() {
        printMessage(messages.getString("print.main.menu"));
    }

    public void printElementMenu(ModelEnum modelEnum) {
        printMessage(MessageFormat.format(messages.getString("print.element.menu"), modelEnum.getName()));
    }

    public void printRelationMenu() {
        printMessage(messages.getString("print.relation.menu"));
    }

    public void printEnterTitle() {
        printMessage(messages.getString("enter.new.title"));
    }

    public void printEnterDescription() {
        printMessage(messages.getString("enter.new.description"));
    }

    public void printUpdateMenu() {
        printMessage(MessageFormat.format(messages.getString("print.update.element.menu"), TITLE, DESCRIPTION));
    }

    public void printUpdateRelationMenu() {
        printMessage(MessageFormat.format(messages.getString("print.update.relation.menu"), MAIN, SUB));
    }

    public void printRelatedElement(Element element, String type, Relation relation) {
        printMessage(MessageFormat.format(messages.getString("print.related.element"), type, element.getId(), element.getTitle(), relation.getType()));
    }

    public void printElement(Element element, Map<Relation, Element> mapElementRelation, ModelEnum modelType) {
        printMessage(MessageFormat.format(messages.getString("print.element"), modelType.getName(), element.getId(), element.getTitle(), element.getDescription()));
        printRelatedElements(mapElementRelation, modelType);
    }

    public void printRelatedElements(Map<Relation, Element> mapElementRelation, ModelEnum modelType) {
        for (ModelEnum model : ModelEnum.values()) {
            if (! isRelatedModel(modelType, model)) {
                continue;
            }
            List<Relation> relations = new ArrayList<>();
            for (Relation relation : mapElementRelation.keySet()) {
                RelationTypeEnum type = relation.getType();
                ModelEnum relatedModel;
                if (modelType == type.getMainModel()) {
                    relatedModel = type.getSubModel();
                } else {
                    relatedModel = type.getMainModel();
                }
                if (relatedModel == model) {
                    relations.add(relation);
                }
            }
            printRelationType(model);
            for (Relation relation : relations) {
                printRelatedElement(mapElementRelation.get(relation), model.getName(), relation);
            }
        }
    }

    private boolean isRelatedModel(ModelEnum modelMain, ModelEnum modelSub) {
        for (RelationTypeEnum type : RelationTypeEnum.values()) {
            if (type.getMainModel() == modelMain && type.getSubModel() == modelSub) {
                return true;
            }
            if (type.getSubModel() == modelMain && type.getMainModel() == modelSub) {
                return true;
            }
        }
        return false;
    }

    private void printRelationType(ModelEnum modelType) {
        printMessage(MessageFormat.format(messages.getString("print.relation.type"), modelType.getName()));
    }

    public void printRelationTypes(List<RelationTypeEnum> types) {
        printMessage(MessageFormat.format(messages.getString("print.relation.types"), types));
    }

    public void printEnterRelation() {
        printMessage(messages.getString("print.enter.relation"));
    }

    public void printRelatedElement(Relation relation) {
        printMessage(MessageFormat.format(messages.getString("print.related.elements"), relation.getId(), relation.getType(), relation.getMainId(), relation.getSubordinateId()));
    }

    public void printAllRelations(List<Relation> relations) {
        if (relations.isEmpty()) {
            printMessage(messages.getString("empty.relations.list"));
            return;
        }
        printMessage(messages.getString("find.relations"));
        for (Relation relation : relations) {
            printRelatedElement(relation);
        }
    }

    public void printMessage(String message) {
        System.out.println(message);
    }
}
