package service.relationProcessor;

import model.Defect;
import model.Relation;
import model.Task;
import service.UniversalModelService;

public class RelationFixesDefect implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Defect elementMian = (Defect) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubordinateId());
        elementMian.addRelatedElement(elementMian.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedDefects(), elementMian);
    }
}
