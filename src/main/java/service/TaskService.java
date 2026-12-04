package service;

import enums.ModelEnum;
import model.Task;
import storage.JsonStorage;

import java.util.Map;

public class TaskService extends UniversalModelService<Task> {
    public TaskService(JsonStorage<Task> storage) {
        super(storage);
    }

    @Override
    public ModelEnum getModelType() {
        return ModelEnum.TASK;
    }

    @Override
    public Map<ModelEnum, UniversalModelService<?>> getMap() {
        return Map.of(ModelEnum.TASK, this);
    }
}
