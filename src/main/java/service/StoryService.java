package service;

import enums.ModelEnum;
import model.Story;
import repository.JsonStorage;

public class StoryService extends UniversalModelService<Story> {
    public StoryService(JsonStorage<Story> storage) {
        super(storage);
    }

    @Override
    public ModelEnum getModelType() {
        return ModelEnum.STORY;
    }

    @Override
    public Story getElement() {
        return new Story();
    }
}
