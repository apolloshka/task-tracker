package service.relationProcessor;

import model.Defect;
import model.Relation;
import model.Task;
import service.UniversalModelService;

public class RelationDefectTask implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Task elementMian = (Task) serviceMain.findById(relation.getMainId());
        Defect elementSub = (Defect) serviceSub.findById(relation.getSubordinateId());
        elementMian.addRelatedElement(elementMian.getRelatedDefects(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedTasks(), elementMian);
    }
}
