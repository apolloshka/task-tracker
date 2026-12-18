package service.relationProcessor;

import model.Relation;
import model.Task;
import service.UniversalModelService;

public interface TaskRelationStrategy extends RelationStrategy {
    @Override
    default void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Task elementMain = (Task) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubId());
        elementMain.addRelatedElement(elementMain.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedTasks(), elementMain);
    }

    @Override
    default void deleteLinkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Task elementMain = (Task) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubId());
        elementMain.getRelatedTasks().remove(elementSub);
        elementSub.getRelatedTasks().remove(elementMain);
    }
}
