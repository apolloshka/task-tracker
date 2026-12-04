package service;

import enums.ModelEnum;
import enums.RelationTypeEnum;
import model.*;

import java.util.List;

import static constants.ElementName.*;
import static constants.UpdateElement.*;

public class PrintService {
    private final RelationService relationService;

    public PrintService(RelationService relationService) {
        this.relationService = relationService;
    }

    //TODO как объединить меню? Падежи разные. Отдельный файл?
    public void printMenu() {
        System.out.println("0 - Выход из приложения");
        System.out.println("1 - Работа с задачами");
        System.out.println("2 - Работа с историями");
        System.out.println("3 - Работа с дефектами");
        System.out.println("4 - Работа с фичами");
        System.out.println("5 - Работа со связями");
        System.out.print("Введите команду: ");
    }

    public void printTaskMenu() {
        System.out.println("0 - Вернуться к главному меню");
        System.out.println("1 - Создать задачу");
        System.out.println("2 - Показать все задачи");
        System.out.println("3 - Удалить задачу");
        System.out.println("4 - Изменить задачу");
        System.out.println("5 - Найти задачу по Id");
        System.out.println("6 - Найти задачу по названию");
        System.out.print("Введите команду: ");
    }

    public void printStoryMenu() {
        System.out.println("0 - Вернуться к главному меню");
        System.out.println("1 - Создать историю");
        System.out.println("2 - Показать все истории");
        System.out.println("3 - Удалить историю");
        System.out.println("4 - Изменить историю");
        System.out.println("5 - Найти историю по Id");
        System.out.println("6 - Найти историю по названию");
        System.out.print("Введите команду: ");
    }

    public void printDefectMenu() {
        System.out.println("0 - Вернуться к главному меню");
        System.out.println("1 - Создать дефект");
        System.out.println("2 - Показать все дефекты");
        System.out.println("3 - Удалить дефект");
        System.out.println("4 - Изменить дефект");
        System.out.println("5 - Найти дефект по Id");
        System.out.println("6 - Найти дефект по названию");
        System.out.print("Введите команду: ");
    }

    public void printFeatureMenu() {
        System.out.println("0 - Вернуться к главному меню");
        System.out.println("1 - Создать фичу");
        System.out.println("2 - Показать все фичи");
        System.out.println("3 - Удалить фичу");
        System.out.println("4 - Изменить фичу");
        System.out.println("5 - Найти фичу по Id");
        System.out.println("6 - Найти фичу по названию");
        System.out.print("Введите команду: ");
    }

    public void printRelationMenu() {
        System.out.println("0 - Вернуться к главному меню");
        System.out.println("1 - Создать связь");
        System.out.println("2 - Показать все связи");
        System.out.println("3 - Удалить связь");
        System.out.println("4 - Изменить связь");
        System.out.print("Введите команду: ");
    }

    public void printEnterTitle() {
        System.out.println("Если хотите отменить создание элемента введите /cancel: ");
        System.out.print("Введите название: ");
    }

    public void printEnterDescription() {
        System.out.println("Если хотите отменить создание элемента введите /cancel: ");
        System.out.print("Введите описание: ");
    }

    public void printUpdateMenu() {
        System.out.println("Что изменить?");
        System.out.println(TITLE + " - название");
        System.out.println(DESCRIPTION + " - описание");
    }

    public void printUpdateRelationMenu() {
        System.out.println("Что изменить?");
        System.out.println(MAIN + " - id главного элемента");
        System.out.println(SUB + " - id зависимого элемента");
    }

    public void printRelatedElement(Element element, String type, Relation relation) {
        System.out.println(
                "Id " + type + ": " + element.getId()
                        + " Название: " + element.getTitle()
                        + " Тип связи: " + relation.getType());
    }

    public void printElement(Element element, List<Relation> relations, ModelEnum modelType) {
        System.out.println("Id " + modelType.getName() + ": " + element.getId()
                + " Название: " + element.getTitle()
                + " Описание: " + element.getDescription());
        printRelatedElements(relations, modelType, element);
    }

    //метод для определения связи, вызывающий принтер связи
    public void printRelatedElements(List<Relation> relations, ModelEnum modelType, Element element) {
        switch (modelType) {
            case ModelEnum.TASK: {
                printRelationType(TASK);
                for (Relation relation : relations) {
                    for (Task relatedTask : ((Task) element).getRelatedTasks()) {
                        if ((relation.getType() == RelationTypeEnum.PARENT_TASK
                                || relation.getType() == RelationTypeEnum.BLOCKS
                                || relation.getType() == RelationTypeEnum.RELATED_TO)
                                && ((relation.getMainId() == element.getId()
                                && relation.getSubordinateId() == relatedTask.getId())
                                || (relation.getSubordinateId() == element.getId()
                                && relation.getMainId() == relatedTask.getId()))) {
                            printRelatedElement(relatedTask, TASK, relation);
                        }
                    }
                }
                printRelationType(STORY);
                for (Relation relation : relations) {
                    for (Story story : ((Task) element).getRelatedStories()) {
                        if (relation.getType() == RelationTypeEnum.STORY_TASK
                                && relation.getMainId() == story.getId()
                                && relation.getSubordinateId() == element.getId()) {
                            printRelatedElement(story, STORY, relation);
                        }
                    }
                }
                printRelationType(DEFECTS);
                for (Relation relation : relations) {
                    for (Defect defect : ((Task) element).getRelatedDefects()) {
                        if ((relation.getType() == RelationTypeEnum.DEFECT_FOUND
                                || relation.getType() == RelationTypeEnum.FIXES_DEFECT)
                                && relation.getMainId() == element.getId()
                                && relation.getSubordinateId() == defect.getId()) {
                            printRelatedElement(defect, DEFECT, relation);
                        }
                    }
                }
                break;
            }
            case ModelEnum.STORY: {
                printRelationType(FEATURE);
                for (Relation relation : relations) {
                    for (Feature feature : ((Story) element).getRelatedFeatures()) {
                        if (relation.getType() == RelationTypeEnum.FEATURE_STORY
                                && relation.getMainId() == feature.getId()
                                && relation.getSubordinateId() == element.getId()) {
                            printRelatedElement(feature, FEATURE, relation);
                        }
                    }
                }
                printRelationType(TASK);
                for (Relation relation : relations) {
                    for (Task task : ((Story) element).getRelatedTasks()) {
                        if (relation.getType() == RelationTypeEnum.STORY_TASK
                                && relation.getMainId() == element.getId()
                                && relation.getSubordinateId() == task.getId()) {
                            printRelatedElement(task, TASK, relation);
                        }
                    }
                }
                printRelationType(DEFECTS);
                for (Relation relation : relations) {
                    for (Defect defect : ((Story) element).getRelatedDefects()) {
                        if (relation.getType() == RelationTypeEnum.STORY_DEFECT
                                && relation.getMainId() == element.getId()
                                && relation.getSubordinateId() == defect.getId()) {
                            printRelatedElement(defect, DEFECT, relation);
                        }
                    }
                }
                break;
            }
            case ModelEnum.DEFECT: {
                printRelationType(TASK);
                for (Relation relation : relations) {
                    for (Task task : ((Defect) element).getRelatedTasks()) {
                        if ((relation.getType() == RelationTypeEnum.DEFECT_FOUND
                                || relation.getType() == RelationTypeEnum.FIXES_DEFECT)
                                && relation.getMainId() == task.getId()
                                && relation.getSubordinateId() == element.getId()) {
                            printRelatedElement(task, TASK, relation);
                        }
                    }
                }
                printRelationType(STORY);
                for (Relation relation : relations) {
                    for (Story story : ((Defect) element).getRelatedStories()) {
                        if (relation.getType() == RelationTypeEnum.STORY_DEFECT
                                && relation.getMainId() == story.getId()
                                && relation.getSubordinateId() == element.getId()) {
                            printRelatedElement(story, STORY, relation);
                        }
                    }
                }
                break;
            }
            case ModelEnum.FEATURE: {
                printRelationType(STORY);
                for (Relation relation : relations) {
                    for (Story story : ((Feature) element).getRelatedStories()) {
                        if (story.getId() == relation.getSubordinateId()) {
                            printRelatedElement(story, STORY, relation);
                        }
                    }
                }
                break;
            }
            default:
                break;
        }
    }

    private void printRelationType(String type) {
        System.out.println("Связанные " + type + ":");
    }

    public void printRelationTypes(List<RelationTypeEnum> types) {
        System.out.println("Выберите один из типов связи: " + types);
    }

    public void printEnterRelation() {
        System.out.print("Если хотите отменить создание элемента введите /cancel: ");
        System.out.println("Тип связи: ");
    }

    public void printRelatedElement(Relation relation) {
        System.out.println("Id связи: " + relation.getId()
                + " Тип связи: " + relation.getType()
                + " id основного элемента: " + relation.getMainId()
                + " id связываемого элемента: " + relation.getSubordinateId()
        );
    }

    public void printAllElements(List<? extends Element> elements, ModelEnum modelType) {
        if (elements.isEmpty()) {
            System.out.println("Список пуст");
            return;
        }
        System.out.println("Найденные элементы:");
        for (Element element : elements) {
            printElement(element, relationService.findRelations(element, modelType), modelType);
        }
    }

    public void printAllRelations(List<Relation> relations) {
        if (relations.isEmpty()) {
            System.out.println("Список связей пуст");
            return;
        }
        System.out.println("Найденные связи:");
        for (Relation relation : relations) {
            printRelatedElement(relation);
        }
    }

    public void printMessage(String message) {
        System.out.println(message);
    }
}
