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

public class ServiceConfig {
    private final Map<ModelEnum, UniversalModelService<?>> serviceMap = new HashMap<>();

    public ServiceConfig() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        JsonStorage<Task> jsonTaskStorage = new JsonStorage<>(mapper, "tasks.json", new TypeReference<List<Task>>() {
        });
        JsonStorage<Story> jsonStoryStorage = new JsonStorage<>(mapper, "stories.json", new TypeReference<List<Story>>() {
        });
        JsonStorage<Defect> jsonDefectStorage = new JsonStorage<>(mapper, "defects.json", new TypeReference<List<Defect>>() {
        });
        JsonStorage<Feature> jsonFeatureStorage = new JsonStorage<>(mapper, "features.json", new TypeReference<List<Feature>>() {
        });
        UniversalModelService<Task> taskService = new TaskService(jsonTaskStorage);
        UniversalModelService<Story> storyService = new StoryService(jsonStoryStorage);
        UniversalModelService<Defect> defectService = new DefectService(jsonDefectStorage);
        UniversalModelService<Feature> featureService = new FeatureService(jsonFeatureStorage);
        //TODO что из вариантов правильнее? putAll ?
        serviceMap.put(taskService.getModelType(), taskService);
        serviceMap.put(storyService.getModelType(), storyService);
        serviceMap.putAll(defectService.getMap());
        serviceMap.put(ModelEnum.FEATURE, featureService);
    }

    public Map<ModelEnum, UniversalModelService<?>> getMap() {
        return serviceMap;
    }
}
