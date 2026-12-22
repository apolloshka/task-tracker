package service.relationProcessor;

import model.Defect;
import model.Task;

public class RelationDefectTask implements RelationStrategy<Task, Defect> {
    @Override
    public boolean linkElements(Task elementMain, Defect elementSub) {
        elementMain.addRelatedElement(elementMain.getRelatedDefects(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedTasks(), elementMain);
        return true;
    }

    @Override
    public boolean deleteLinkElements(Task elementMain, Defect elementSub) {
        elementMain.getRelatedDefects().remove(elementSub);
        elementSub.getRelatedTasks().remove(elementMain);
        return true;
    }
}
