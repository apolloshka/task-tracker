package service.relationProcessor;

import model.Defect;
import model.Relation;
import model.Task;
import service.UniversalModelService;

public class RelationDefectTask implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Task elementMian = (Task) serviceMain.findById(relation.getMainId());
        Defect elementSub = (Defect) serviceSub.findById(relation.getSubId());
        elementMian.addRelatedElement(elementMian.getRelatedDefects(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedTasks(), elementMian);
    }

    @Override
    public void deleteLinkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Task elementMian = (Task) serviceMain.findById(relation.getMainId());
        Defect elementSub = (Defect) serviceSub.findById(relation.getSubId());
        elementMian.getRelatedDefects().remove(elementSub);
        elementSub.getRelatedTasks().remove(elementMian);
    }
}
