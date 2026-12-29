package service.relationProcessor;

import model.Defect;
import model.Task;

public class RelationFixesDefect implements RelationStrategy<Defect, Task> {
    @Override
    public boolean linkElements(Defect elementMain, Task elementSub) {
        elementMain.addRelatedElement(elementMain.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedDefects(), elementMain);
        return true;
    }

    @Override
    public boolean deleteLinkElements(Defect elementMain, Task elementSub) {
        elementMain.getRelatedTasks().remove(elementSub);
        elementSub.getRelatedDefects().remove(elementMain);
        return true;
    }
}
