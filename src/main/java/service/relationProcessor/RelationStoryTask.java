package service.relationProcessor;

import model.Story;
import model.Task;

public class RelationStoryTask implements RelationStrategy<Story, Task> {
    @Override
    public boolean linkElements(Story elementMain, Task elementSub) {
        elementMain.addRelatedElement(elementMain.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedStories(), elementMain);
        return true;
    }

    @Override
    public boolean deleteLinkElements(Story elementMain, Task elementSub) {
        elementMain.getRelatedTasks().remove(elementSub);
        elementSub.getRelatedStories().remove(elementMain);
        return true;
    }
}
