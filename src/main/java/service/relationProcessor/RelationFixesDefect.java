package service.relationProcessor;

import model.Defect;
import model.Relation;
import model.Task;
import service.UniversalModelService;

public class RelationFixesDefect implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Defect elementMain = (Defect) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubId());
        elementMain.addRelatedElement(elementMain.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedDefects(), elementMain);
    }

    @Override
    public void deleteLinkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Defect elementMain = (Defect) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubId());
        elementMain.getRelatedTasks().remove(elementSub);
        elementSub.getRelatedDefects().remove(elementMain);
    }
}
