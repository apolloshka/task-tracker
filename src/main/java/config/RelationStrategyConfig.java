package config;

import enums.RelationTypeEnum;
import service.relationProcessor.*;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class RelationStrategyConfig {
    private static final Map<RelationTypeEnum, RelationStrategy> relationStrategies = new EnumMap<>(RelationTypeEnum.class);

    private RelationStrategyConfig() {
    }

    static {
        relationStrategies.put(RelationTypeEnum.FEATURE_STORY, new RelationFeatureStory());
        relationStrategies.put(RelationTypeEnum.STORY_TASK, new RelationStoryTask());
        relationStrategies.put(RelationTypeEnum.STORY_DEFECT, new RelationStoryDefect());
        relationStrategies.put(RelationTypeEnum.PARENT_TASK, new RelationParentTask());
        relationStrategies.put(RelationTypeEnum.BLOCKS, new RelationBlocks());
        relationStrategies.put(RelationTypeEnum.RELATED_TO, new RelationRelatedTo());
        relationStrategies.put(RelationTypeEnum.DEFECT_FOUND, new RelationDefectTask());
        relationStrategies.put(RelationTypeEnum.FIXES_DEFECT, new RelationFixesDefect());
        validateStrategyMap();
    }

    public static Map<RelationTypeEnum, RelationStrategy> getRelationStrategies() {
        return Collections.unmodifiableMap(relationStrategies);
    }

    private static void validateStrategyMap() {
        for (RelationTypeEnum type : RelationTypeEnum.values()) {
            if (relationStrategies.get(type) == null) {
                throw new IllegalStateException("Отсутствует стратегия для типа связи " + type.name());
            }
        }
    }
}
