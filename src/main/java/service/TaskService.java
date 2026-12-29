package service;

import enums.ModelEnum;
import model.Task;
import repository.JsonStorage;

public class TaskService extends UniversalModelService<Task> {
    public TaskService(JsonStorage<Task> storage) {
        super(storage);
    }

    @Override
    public ModelEnum getModelType() {
        return ModelEnum.TASK;
    }

    @Override
    public Task getElement() {
        return new Task();
    }
}
