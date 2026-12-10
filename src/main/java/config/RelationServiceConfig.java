package config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import enums.RelationTypeEnum;
import service.RelationService;
import service.relationProcessor.*;
import storage.JsonRelationStorage;

import java.util.HashMap;
import java.util.Map;

public class RelationServiceConfig {
    private static final RelationService relationService;
    private static final Map<RelationTypeEnum, RelationStrategy> relationStrategies;

    static {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        JsonRelationStorage jsonRelationStorage = new JsonRelationStorage(mapper);
        relationStrategies = new HashMap<>();
        relationStrategies.put(RelationTypeEnum.FEATURE_STORY, new RelationFeatureStory());
        relationStrategies.put(RelationTypeEnum.STORY_TASK, new RelationStoryTask());
        relationStrategies.put(RelationTypeEnum.STORY_DEFECT, new RelationStoryDefect());
        relationStrategies.put(RelationTypeEnum.PARENT_TASK, new RelationTasks());
        relationStrategies.put(RelationTypeEnum.BLOCKS, new RelationTasks());
        relationStrategies.put(RelationTypeEnum.RELATED_TO, new RelationTasks());
        relationStrategies.put(RelationTypeEnum.DEFECT_FOUND, new RelationDefectTask());
        relationStrategies.put(RelationTypeEnum.FIXES_DEFECT, new RelationFixesDefect());
        relationService = new RelationService(jsonRelationStorage);
    }

    public static RelationService getRelationService() {
        return relationService;
    }

    public static Map<RelationTypeEnum, RelationStrategy> getRelationStrategies() {
        return relationStrategies;
    }
}
