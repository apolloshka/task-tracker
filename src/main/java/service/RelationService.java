package service;

import enums.ModelEnum;
import enums.RelationTypeEnum;
import exception.ElementNotFoundException;
import exception.InvalidElementException;
import model.Element;
import model.Relation;
import service.relationProcessor.RelationStrategy;
import storage.JsonRelationStorage;

import java.io.IOException;
import java.util.*;

import static config.PrintServiceConfig.getPrintService;
import static config.RelationServiceConfig.getRelationStrategies;
import static config.UniversalModelServiceConfig.getMap;

public class RelationService {
    private int id = 1;
    public final List<Relation> relations;
    private final JsonRelationStorage storage;
    private final Map<ModelEnum, UniversalModelService<?>> serviceMap = getMap();
    private final Map<RelationTypeEnum, RelationStrategy> relationStrategies = getRelationStrategies();
    private final PrintService printService = getPrintService();
    private final String RELATION = "Связь";
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");

    public RelationService(JsonRelationStorage storage) {
        relations = new ArrayList<>();
        this.storage = storage;
    }

    public List<RelationTypeEnum> getRelationType() {
        return List.of(RelationTypeEnum.values());
    }

    public List<Relation> getRelations() {
        return new ArrayList<>(relations);
    }

    public RelationService getService() {
        return this;
    }

    public void addRelation(Relation newRelation) {
        for (Relation relation : relations) {
            if (relation.getType() == newRelation.getType()
                    && relation.getMainId() == newRelation.getMainId()
                    && relation.getSubordinateId() == newRelation.getSubordinateId()) {
                throw new InvalidElementException(messages.getString("relations.exist"));
            }
        }
        newRelation.setId(id);
        id++;
        relations.add(newRelation);
    }

    //TODO подумать над склонениями!
    public void createRelation(Relation relation) {
        for (Relation existRelation : relations) {
            if (existRelation.getType() == relation.getType() && existRelation.getMainId() == relation.getMainId()
                    && existRelation.getSubordinateId() == relation.getSubordinateId()) {
                throw new InvalidElementException(messages.getString("relation.exist"));
            }
        }
        createRelations(relation);
        saveRelation(relation);
    }

    private void createRelations(Relation relation) {
        RelationTypeEnum type = relation.getType();
        UniversalModelService<?> serviceMain = serviceMap.get(type.getModelEnumMain());
        UniversalModelService<?> serviceSub = serviceMap.get(type.getModelEnumSub());
        relationStrategies.get(type).linkElements(relation, serviceMain, serviceSub);
    }

    private void saveRelation(Relation relation) {
        try {
            addRelation(relation);
            printService.printRelatedElement(relation);
            saveRelationToJson(getRelations());
        } catch (IOException e) {
            printService.printMessage(messages.getString("not.success.to.save.relation"));
        }
    }

    public void deleteRelation(int id) {
        Relation relation = findRelationById(id);
        relations.remove(relation);
    }

    public Relation findRelationById(int id) {
        for (Relation relation : relations) {
            if (relation.getId() == id) {
                return relation;
            }
        }
        throw new ElementNotFoundException(RELATION, id);
    }

    public void updateRelation(
            int id,
            int mainId,
            int subordinateId) {
        Relation relation = findRelationById(id);
        if (mainId == 0 && subordinateId == 0) {
            throw new InvalidElementException(messages.getString("not.data.to.update"));
        }
        if (mainId != 0) {
            relation.setMainId(mainId);
        }
        if (subordinateId != 0) {
            relation.setSubordinateId(subordinateId);
        }
    }

    public List<Relation> findRelations(Element element, ModelEnum modelType) {
        List<Relation> foundRelations = new ArrayList<>();
        for (Relation relation : relations) {
            RelationTypeEnum type = relation.getType();
            if ((type.getModelEnumMain() == modelType && relation.getMainId() == element.getId())
                    || (type.getModelEnumSub() == modelType && relation.getSubordinateId() == element.getId())) {
                foundRelations.add(relation);
            }
        }
        return foundRelations;
    }

    public Map<Relation, Element> findRelatedElements(List<Relation> relations, Element element, ModelEnum modelType) {
        Map<Relation, Element> relatedElements = new HashMap<>();
        for (Relation relation : relations) {
            RelationTypeEnum type = relation.getType();
            ModelEnum relatedModel;
            int relatedId;
            if (type.getModelEnumMain() == modelType && relation.getMainId() == element.getId()) {
                relatedModel = type.getModelEnumSub();
                relatedId = relation.getSubordinateId();
            } else if (type.getModelEnumSub() == modelType && relation.getSubordinateId() == element.getId()) {
                relatedModel = type.getModelEnumMain();
                relatedId = relation.getMainId();
            } else {
                continue;
            }
            UniversalModelService<?> service = serviceMap.get(relatedModel);
            Element relatedElement = service.findById(relatedId);
            relatedElements.put(relation, relatedElement);
        }
        return relatedElements;
    }

    public void restoreAllRelations() {
        for (Relation relation : relations) {
            createRelations(relation);
        }
    }

    public void saveRelationToJson(List<Relation> relations) throws IOException {
        storage.saveRelations(relations);
    }

    public void load() throws IOException {
        List<Relation> loadedElements = storage.load();
        int nextId = 1;
        for (Relation relation : loadedElements) {
            if (relation.getId() >= nextId) {
                nextId = relation.getId() + 1;
            }
        }
        relations.addAll(loadedElements);
        id = nextId;
    }
}
