package config;

import com.fasterxml.jackson.core.type.TypeReference;
import enums.ModelEnum;
import model.Defect;
import model.Feature;
import model.Story;
import model.Task;
import repository.JsonStorage;
import service.*;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import static config.MapperConfig.getMapper;
import static org.apache.commons.lang3.EnumUtils.getEnumList;

public final class UniversalModelServiceConfig {
    private static final Map<ModelEnum, UniversalModelService<?>> serviceMap;
    private static final String TASKS_JSON = "tasks.json";
    private static final String STORIES_JSON = "stories.json";
    private static final String DEFECTS_JSON = "defects.json";
    private static final String FEATURES_JSON = "features.json";

    private UniversalModelServiceConfig() {
    }

    static {
        JsonStorage<Task> jsonTaskStorage = new JsonStorage<>(getMapper(), TASKS_JSON, new TypeReference<>() {
        });
        JsonStorage<Story> jsonStoryStorage = new JsonStorage<>(getMapper(), STORIES_JSON, new TypeReference<>() {
        });
        JsonStorage<Defect> jsonDefectStorage = new JsonStorage<>(getMapper(), DEFECTS_JSON, new TypeReference<>() {
        });
        JsonStorage<Feature> jsonFeatureStorage = new JsonStorage<>(getMapper(), FEATURES_JSON, new TypeReference<>() {
        });
        TaskService taskService = new TaskService(jsonTaskStorage);
        StoryService storyService = new StoryService(jsonStoryStorage);
        DefectService defectService = new DefectService(jsonDefectStorage);
        FeatureService featureService = new FeatureService(jsonFeatureStorage);
        Map<ModelEnum, UniversalModelService<?>> services = new EnumMap<>(ModelEnum.class);
        services.put(taskService.getModelType(), taskService);
        services.put(storyService.getModelType(), storyService);
        services.put(defectService.getModelType(), defectService);
        services.put(featureService.getModelType(), featureService);
        serviceMap = Collections.unmodifiableMap(services);
        validateServiceMap();
    }

    public static Map<ModelEnum, UniversalModelService<?>> getMap() {
        return serviceMap;
    }

    private static void validateServiceMap() {
        for (ModelEnum model : getEnumList(ModelEnum.class)) {
            if (serviceMap.get(model) == null) {
                throw new IllegalStateException("Отсутствует сервис " + model.getName());
            }
        }
    }
}
