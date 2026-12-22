package service;

import enums.ModelEnum;
import enums.RelationTypeEnum;
import exception.ElementNotFoundException;
import exception.InvalidElementException;
import exception.InvalidJsonException;
import model.Element;
import model.Relation;
import service.relationProcessor.RelationStrategy;
import storage.JsonStorage;

import java.io.IOException;
import java.util.*;

import static config.RelationStrategyConfig.getRelationStrategies;
import static config.UniversalModelServiceConfig.getMap;

public class RelationService {
    private int id = 1;
    private final List<Relation> relations;
    private final JsonStorage<Relation> storage;
    private final Map<ModelEnum, UniversalModelService<?>> serviceMap = getMap();
    private final Map<RelationTypeEnum, RelationStrategy> relationStrategies = getRelationStrategies();
    private final String RELATION = "Связь";
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");
    private boolean loadedRelation = false;
    private static final int CURRENT_ID = 0;

    public RelationService(JsonStorage<Relation> storage) {
        relations = new ArrayList<>();
        this.storage = storage;
    }

    public List<RelationTypeEnum> getRelationType() {
        return List.of(RelationTypeEnum.values());
    }

    public List<Relation> getRelations() {
        validateLoad();
        return new ArrayList<>(relations);
    }

    private void addRelation(Relation newRelation) {
        newRelation.setId(id);
        id++;
        relations.add(newRelation);
    }

    //TODO подумать над склонениями!
    public void createRelation(Relation relation) throws IOException {
        validateLoad();
        for (Relation existRelation : relations) {
            if (existRelation.getType() == relation.getType() && existRelation.getMainId() == relation.getMainId()
                    && existRelation.getSubId() == relation.getSubId()) {
                throw new InvalidElementException(messages.getString("relation.exist"));
            }
        }
        validateRelationEndpoints(relation.getType(), relation.getMainId(), relation.getSubId());
        addRelation(relation);
        save();
        linkRelation(relation);
    }

    public boolean deleteRelation(int id) {
        Relation relation = findRelationById(id);
        relations.remove(relation);
        return unLink(relation);
    }

    private boolean deleteFromMapElements(Relation relation) {
        RelationTypeEnum type = relation.getType();
        RelationStrategy strategy = relationStrategies.get(type);
        UniversalModelService<?> serviceMain = serviceMap.get(type.getMainModel());
        UniversalModelService<?> serviceSub = serviceMap.get(type.getSubModel());
        Element mainElement = serviceMain.findById(relation.getMainId());
        Element subElement = serviceSub.findById(relation.getSubId());
        return strategy.deleteLinkElements(mainElement, subElement);
    }

    private boolean hasRelation(Relation deletedRelation) {
        RelationTypeEnum deletedType = deletedRelation.getType();
        for (Relation relation : relations) {
            if (relation == deletedRelation) {
                continue;
            }
            RelationTypeEnum type = relation.getType();
            boolean hasRelationMain =
                    type.getMainModel() == deletedType.getMainModel()
                            && type.getSubModel() == deletedType.getSubModel()
                            && relation.getMainId() == deletedRelation.getMainId()
                            && relation.getSubId() == deletedRelation.getSubId();
            boolean hasRelationSub =
                    type.getMainModel() == deletedType.getSubModel()
                            && type.getSubModel() == deletedType.getMainModel()
                            && relation.getMainId() == deletedRelation.getSubId()
                            && relation.getSubId() == deletedRelation.getMainId();
            if (hasRelationMain || hasRelationSub) {
                return true;
            }
        }
        return false;
    }

    public Relation findRelationById(int id) {
        validateLoad();
        for (Relation relation : relations) {
            if (relation.getId() == id) {
                return relation;
            }
        }
        throw new ElementNotFoundException(RELATION, id);
    }

    public boolean updateRelation(int id, int mainId, int subId) {
        Relation relation = findRelationById(id);
        if (CURRENT_ID == mainId && CURRENT_ID == subId) {
            throw new InvalidElementException(messages.getString("not.data.to.update"));
        }
        if (CURRENT_ID == mainId) {
            mainId = relation.getMainId();
        }
        if (CURRENT_ID == subId) {
            subId = relation.getSubId();
        }
        if (mainId == relation.getMainId()
                && subId == relation.getSubId()) {
            throw new InvalidElementException(
                    messages.getString("relation.update.unchanged"));
        }
        RelationTypeEnum type = relation.getType();
        validateRelationEndpoints(type, mainId, subId);
        for (Relation existingRelation : relations) {
            if (existingRelation == relation) {
                continue;
            }
            if (existingRelation.getType() == type && existingRelation.getMainId() == mainId
                    && existingRelation.getSubId() == subId) {
                throw new InvalidElementException(messages.getString("relation.exist"));
            }
        }
        unLink(relation);
        relation.setMainId(mainId);
        relation.setSubId(subId);
        boolean isLinkNewElements = linkRelation(relation);
        return isLinkNewElements;
    }

    private boolean unLink(Relation relation) {
        if (hasRelation(relation)) {
            return false;
        }
        try {
            return deleteFromMapElements(relation);
        } catch (ElementNotFoundException e) {
            return false;
        }
    }

    public boolean linkRelation(Relation relation) {
        RelationTypeEnum type = relation.getType();
        RelationStrategy strategy = relationStrategies.get(type);
        if (strategy == null) {
            return false;
        }
        UniversalModelService<?> serviceMain = serviceMap.get(type.getMainModel());
        UniversalModelService<?> serviceSub = serviceMap.get(type.getSubModel());
        Element mainElement = serviceMain.findById(relation.getMainId());
        Element subElement = serviceSub.findById(relation.getSubId());
        boolean isLink = strategy.linkElements(mainElement, subElement);
        return isLink;
    }

    public List<Relation> findRelations(Element element, ModelEnum modelType) {
        validateLoad();
        List<Relation> foundRelations = new ArrayList<>();
        for (Relation relation : relations) {
            RelationTypeEnum type = relation.getType();
            if ((type.getMainModel() == modelType && relation.getMainId() == element.getId())
                    || (type.getSubModel() == modelType && relation.getSubId() == element.getId())) {
                foundRelations.add(relation);
            }
        }
        return foundRelations;
    }

    public Map<Relation, Element> findRelatedElements(List<Relation> relations, Element element, ModelEnum modelType) {
        validateLoad();
        Map<Relation, Element> relatedElements = new HashMap<>();
        for (Relation relation : relations) {
            RelationTypeEnum type = relation.getType();
            ModelEnum relatedModel;
            int relatedId;
            if (type.getMainModel() == modelType && relation.getMainId() == element.getId()) {
                relatedModel = type.getSubModel();
                relatedId = relation.getSubId();
            } else if (type.getSubModel() == modelType && relation.getSubId() == element.getId()) {
                relatedModel = type.getMainModel();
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

    public void validateRelationEndpoints(RelationTypeEnum type, int mainId, int subId) {
        ModelEnum mainModel = type.getMainModel();
        ModelEnum subModel = type.getSubModel();
        serviceMap.get(mainModel).findById(mainId);
        serviceMap.get(subModel).findById(subId);
        if (mainModel == ModelEnum.TASK && subModel == ModelEnum.TASK
                && mainId == subId) {
            throw new InvalidElementException(messages.getString("can.not.related.to.itself"));
        }
    }

    public void save() throws IOException {
        validateLoad();
        storage.save(relations);
    }

    private void validateLoad() {
        if (! loadedRelation) {
            throw new InvalidJsonException(messages.getString("error.json"));
        }
    }

    public void load() throws IOException {
        loadedRelation = false;
        List<Relation> loadedElements = storage.load();
        int nextId = 1;
        for (Relation relation : loadedElements) {
            if (null == relation.getType()) {
                throw new InvalidJsonException(messages.getString("error.json"));
            }
            if (relation.getId() >= nextId) {
                nextId = relation.getId() + 1;
            }
        }
        relations.addAll(loadedElements);
        id = nextId;
        loadedRelation = true;
    }
}
