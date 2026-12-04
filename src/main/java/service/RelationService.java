package service;

import enums.ModelEnum;
import enums.RelationTypeEnum;
import exception.InvalidElementException;
import exception.RelationNotFoundException;
import model.*;
import storage.JsonRelationStorage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RelationService {
    private int id = 1;
    public final List<Relation> relations;
    private final JsonRelationStorage storage;
    private final Map<ModelEnum, UniversalModelService<?>> serviceMap;

    public RelationService(JsonRelationStorage storage, Map<ModelEnum, UniversalModelService<?>> serviceMap) {
        relations = new ArrayList<>();
        this.storage = storage;
        this.serviceMap = serviceMap;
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
                throw new InvalidElementException("Связь уже существует");
            }
        }
        newRelation.setId(id);
        id++;
        relations.add(newRelation);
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
        throw new RelationNotFoundException(id);
    }

    public void updateRelation(
            int id,
            int mainId,
            int subordinateId) {
        Relation relation = findRelationById(id);
        if (mainId == 0 && subordinateId == 0) {
            throw new InvalidElementException("Не указаны данные для изменения");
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
        switch (modelType) {
            case ModelEnum.FEATURE: {
                for (Relation relation : relations) {
                    if (relation.getType() == RelationTypeEnum.FEATURE_STORY && relation.getMainId() == element.getId()) {
                        foundRelations.add(relation);
                    }
                }
                return foundRelations;
            }
            case ModelEnum.STORY: {
                for (Relation relation : relations) {
                    if ((relation.getType() == RelationTypeEnum.FEATURE_STORY
                            && relation.getSubordinateId() == element.getId())
                            || ((relation.getType() == RelationTypeEnum.STORY_TASK
                            || relation.getType() == RelationTypeEnum.STORY_DEFECT)
                            && relation.getMainId() == element.getId())) {
                        foundRelations.add(relation);
                    }
                }
                return foundRelations;
            }
            case ModelEnum.TASK: {
                for (Relation relation : relations) {
                    if ((relation.getType() == RelationTypeEnum.STORY_TASK
                            && relation.getSubordinateId() == element.getId())
                            || ((relation.getType() == RelationTypeEnum.PARENT_TASK
                            || relation.getType() == RelationTypeEnum.BLOCKS
                            || relation.getType() == RelationTypeEnum.RELATED_TO)
                            && (relation.getMainId() == element.getId()
                            || relation.getSubordinateId() == element.getId()))
                            || ((relation.getType() == RelationTypeEnum.DEFECT_FOUND
                            || relation.getType() == RelationTypeEnum.FIXES_DEFECT)
                            && relation.getMainId() == element.getId())) {
                        foundRelations.add(relation);
                    }
                }
                return foundRelations;
            }
            case ModelEnum.DEFECT: {
                for (Relation relation : relations) {
                    if ((relation.getType() == RelationTypeEnum.STORY_DEFECT
                            || relation.getType() == RelationTypeEnum.DEFECT_FOUND
                            || relation.getType() == RelationTypeEnum.FIXES_DEFECT)
                            && relation.getSubordinateId() == element.getId()) {
                        foundRelations.add(relation);
                    }
                }
                return foundRelations;
            }
            default: {
                break;
            }
        }
        return foundRelations;
    }
    //TODO объединить методы рестора связей

    public void restoreRelation(ModelEnum modelTypeMain, ModelEnum modelTypeSub) {
        UniversalModelService<?> serviceMain = serviceMap.get(modelTypeMain);
        UniversalModelService<?> serviceSub = serviceMap.get(modelTypeSub);
        for (Relation relation : relations) {
            switch (modelTypeMain) {
                case ModelEnum.FEATURE: {
                    if (relation.getType() == RelationTypeEnum.FEATURE_STORY
                            && modelTypeSub == ModelEnum.STORY) {
                        Feature feature = (Feature) serviceMain.findById(relation.getMainId());
                        Story story = (Story) serviceSub.findById(relation.getSubordinateId());
                        feature.addRelatedElement(feature.getRelatedStories(), story);
                        story.addRelatedElement(story.getRelatedFeatures(), feature);
                    }
                    break;
                }
                case ModelEnum.STORY: {
                    if (relation.getType() == RelationTypeEnum.STORY_TASK
                            && modelTypeSub == ModelEnum.TASK) {
                        Story story = (Story) serviceMain.findById(relation.getMainId());
                        Task task = (Task) serviceSub.findById(relation.getSubordinateId());
                        story.addRelatedElement(story.getRelatedTasks(), task);
                        task.addRelatedElement(task.getRelatedStories(), story);
                    }
                    if (relation.getType() == RelationTypeEnum.STORY_DEFECT
                            && modelTypeSub == ModelEnum.DEFECT) {
                        Story story = (Story) serviceMain.findById(relation.getMainId());
                        Defect defect = (Defect) serviceSub.findById(relation.getSubordinateId());
                        story.addRelatedElement(story.getRelatedDefects(), defect);
                        defect.addRelatedElement(defect.getRelatedStories(), story);
                    }
                    break;
                }
                case ModelEnum.TASK: {
                    if (relation.getType() == RelationTypeEnum.PARENT_TASK && modelTypeSub == ModelEnum.TASK) {
                        Task taskMain = (Task) serviceMain.findById(relation.getMainId());
                        Task taskSub = (Task) serviceSub.findById(relation.getSubordinateId());
                        taskMain.addRelatedElement(taskMain.getRelatedTasks(), taskSub);
                        taskSub.addRelatedElement(taskSub.getRelatedTasks(), taskMain);
                    }
                    if (relation.getType() == RelationTypeEnum.BLOCKS && modelTypeSub == ModelEnum.TASK) {
                        Task taskMain = (Task) serviceMain.findById(relation.getMainId());
                        Task taskSub = (Task) serviceSub.findById(relation.getSubordinateId());
                        taskMain.addRelatedElement(taskMain.getRelatedTasks(), taskSub);
                        taskSub.addRelatedElement(taskSub.getRelatedTasks(), taskMain);
                    }
                    if (relation.getType() == RelationTypeEnum.RELATED_TO && modelTypeSub == ModelEnum.TASK) {
                        Task taskMain = (Task) serviceMain.findById(relation.getMainId());
                        Task taskSub = (Task) serviceSub.findById(relation.getSubordinateId());
                        taskMain.addRelatedElement(taskMain.getRelatedTasks(), taskSub);
                        taskSub.addRelatedElement(taskSub.getRelatedTasks(), taskMain);
                    }
                    if (relation.getType() == RelationTypeEnum.DEFECT_FOUND && modelTypeSub == ModelEnum.DEFECT) {
                        Task task = (Task) serviceMain.findById(relation.getMainId());
                        Defect defect = (Defect) serviceSub.findById(relation.getSubordinateId());
                        task.addRelatedElement(task.getRelatedDefects(), defect);
                        defect.addRelatedElement(defect.getRelatedTasks(), task);
                    }
                    if (relation.getType() == RelationTypeEnum.FIXES_DEFECT && modelTypeSub == ModelEnum.DEFECT) {
                        Task task = (Task) serviceMain.findById(relation.getMainId());
                        Defect defect = (Defect) serviceSub.findById(relation.getSubordinateId());
                        task.addRelatedElement(task.getRelatedDefects(), defect);
                        defect.addRelatedElement(defect.getRelatedTasks(), task);
                    }
                    break;
                }
                default: {
                    break;
                }
            }
        }
    }
//    public void restoreFeatureStoryRelations(UniversalModelService<Feature> featureService, UniversalModelService<Story> storyService) {
//        for (Relation relation : relations) {
//            if (relation.getType() == RelationTypeEnum.FEATURE_STORY) {
//                Feature feature = featureService.findById(relation.getMainId());
//                Story story = storyService.findById(relation.getSubordinateId());
//                feature.addRelatedElement(feature.getRelatedStories(), story);
//                story.addRelatedElement(story.getRelatedFeatures(), feature);
//            }
//        }
//    }
//    public void restoreStoryTaskRelations(UniversalModelService<Story> storyService, UniversalModelService<Task> taskService) {
//        for (Relation relation : relations) {
//            if (relation.getType() == RelationTypeEnum.STORY_TASK) {
//                Story story = storyService.findById(relation.getMainId());
//                Task task = taskService.findById(relation.getSubordinateId());
//                story.addRelatedElement(story.getRelatedTasks(), task);
//                task.addRelatedElement(task.getRelatedStories(), story);
//            }
//        }
//    }
//    public void restoreStoryDefectRelations(UniversalModelService<Story> storyService, UniversalModelService<Defect> defectService) {
//        for (Relation relation : relations) {
//            if (relation.getType() == RelationTypeEnum.STORY_DEFECT) {
//                Story story = storyService.findById(relation.getMainId());
//                Defect defect = defectService.findById(relation.getSubordinateId());
//                story.addRelatedElement(story.getRelatedDefects(), defect);
//                defect.addRelatedElement(defect.getRelatedStories(), story);
//            }
//        }
//    }
//    public void restoreParentTaskRelations(UniversalModelService<Task> taskServiceMain, UniversalModelService<Task> taskServiceSub) {
//        for (Relation relation : relations) {
//            if (relation.getType() == RelationTypeEnum.PARENT_TASK) {
//                Task taskMain = taskServiceMain.findById(relation.getMainId());
//                Task taskSub = taskServiceSub.findById(relation.getSubordinateId());
//                taskMain.addRelatedElement(taskMain.getRelatedTasks(), taskSub);
//                taskSub.addRelatedElement(taskSub.getRelatedTasks(), taskMain);
//            }
//        }
//    }
//    public void restoreBlockTaskRelations(UniversalModelService<Task> taskServiceMain, UniversalModelService<Task> taskServiceSub) {
//        for (Relation relation : relations) {
//            if (relation.getType() == RelationTypeEnum.BLOCKS) {
//                Task taskMain = taskServiceMain.findById(relation.getMainId());
//                Task taskSub = taskServiceSub.findById(relation.getSubordinateId());
//                taskMain.addRelatedElement(taskMain.getRelatedTasks(), taskSub);
//                taskSub.addRelatedElement(taskSub.getRelatedTasks(), taskMain);
//            }
//        }
//    }
//    public void restoreRelatedToTaskRelations(UniversalModelService<Task> taskServiceMain, UniversalModelService<Task> taskServiceSub) {
//        for (Relation relation : relations) {
//            if (relation.getType() == RelationTypeEnum.RELATED_TO) {
//                Task taskMain = taskServiceMain.findById(relation.getMainId());
//                Task taskSub = taskServiceSub.findById(relation.getSubordinateId());
//                taskMain.addRelatedElement(taskMain.getRelatedTasks(), taskSub);
//                taskSub.addRelatedElement(taskSub.getRelatedTasks(), taskMain);
//            }
//        }
//    }
//    public void restoreRelatedTaskRelations(UniversalModelService<Task> taskService, UniversalModelService<Defect> defectService) {
//        for (Relation relation : relations) {
//            if (relation.getType() == RelationTypeEnum.DEFECT_FOUND) {
//                Task task = taskService.findById(relation.getMainId());
//                Defect defect = defectService.findById(relation.getSubordinateId());
//                task.addRelatedElement(task.getRelatedDefects(), defect);
//                defect.addRelatedElement(defect.getRelatedTasks(), task);
//            }
//        }
//    }
//    public void restoreFixesTaskRelations(UniversalModelService<Task> taskService, UniversalModelService<Defect> defectService) {
//        for (Relation relation : relations) {
//            if (relation.getType() == RelationTypeEnum.FIXES_DEFECT) {
//                Task task = taskService.findById(relation.getMainId());
//                Defect defect = defectService.findById(relation.getSubordinateId());
//                task.addRelatedElement(task.getRelatedDefects(), defect);
//                defect.addRelatedElement(defect.getRelatedTasks(), task);
//            }
//        }
//    }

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
