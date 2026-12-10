package service.relationProcessor;

import model.Relation;
import model.Task;
import service.UniversalModelService;

public class RelationTasks implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Task elementMian = (Task) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubordinateId());
        elementMian.addRelatedElement(elementMian.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedTasks(), elementMian);
    }
}
