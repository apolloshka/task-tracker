package config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import enums.ModelEnum;
import model.Defect;
import model.Feature;
import model.Story;
import model.Task;
import service.*;
import storage.JsonStorage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UniversalModelServiceConfig {
    private static final Map<ModelEnum, UniversalModelService<?>> serviceMap = new HashMap<>();
    private static final String TASKS_JSON = "tasks.json";
    private static final String STORIES_JSON = "stories.json";
    private static final String DEFECTS_JSON = "defects.json";
    private static final String FEATURES_JSON = "features.json";

    static {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        JsonStorage<Task> jsonTaskStorage = new JsonStorage<>(mapper, TASKS_JSON, new TypeReference<List<Task>>() {
        });
        JsonStorage<Story> jsonStoryStorage = new JsonStorage<>(mapper, STORIES_JSON, new TypeReference<List<Story>>() {
        });
        JsonStorage<Defect> jsonDefectStorage = new JsonStorage<>(mapper, DEFECTS_JSON, new TypeReference<List<Defect>>() {
        });
        JsonStorage<Feature> jsonFeatureStorage = new JsonStorage<>(mapper, FEATURES_JSON, new TypeReference<List<Feature>>() {
        });
        TaskService taskService = new TaskService(jsonTaskStorage);
        StoryService storyService = new StoryService(jsonStoryStorage);
        DefectService defectService = new DefectService(jsonDefectStorage);
        FeatureService featureService = new FeatureService(jsonFeatureStorage);
        serviceMap.put(taskService.getModelType(), taskService);
        serviceMap.put(storyService.getModelType(), storyService);
        serviceMap.put(defectService.getModelType(), defectService);
        serviceMap.put(featureService.getModelType(), featureService);
    }

    public static Map<ModelEnum, UniversalModelService<?>> getMap() {
        return serviceMap;
    }
}
