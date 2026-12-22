package service.relationProcessor;

import model.Task;

public interface TaskRelationStrategy extends RelationStrategy<Task, Task> {
    @Override
    default boolean linkElements(Task elementMain, Task elementSub) {
        elementMain.addRelatedElement(elementMain.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedTasks(), elementMain);
        return true;
    }

    @Override
    default boolean deleteLinkElements(Task elementMain, Task elementSub) {
        elementMain.getRelatedTasks().remove(elementSub);
        elementSub.getRelatedTasks().remove(elementMain);
        return true;
    }
}
