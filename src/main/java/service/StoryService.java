package service;

import enums.ModelEnum;
import model.Story;
import storage.JsonStorage;

import java.util.Map;

public class StoryService extends UniversalModelService<Story> {
    public StoryService(JsonStorage<Story> storage) {
        super(storage);
    }

    @Override
    public ModelEnum getModelType() {
        return ModelEnum.STORY;
    }

    @Override
    public Map<ModelEnum, UniversalModelService<?>> getMap() {
        return Map.of(ModelEnum.STORY, this);
    }
}
