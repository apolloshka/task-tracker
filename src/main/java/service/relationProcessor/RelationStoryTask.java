package service.relationProcessor;

import model.Relation;
import model.Story;
import model.Task;
import service.UniversalModelService;

public class RelationStoryTask implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Story elementMain = (Story) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubId());
        elementMain.addRelatedElement(elementMain.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedStories(), elementMain);
    }

    @Override
    public void deleteLinkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Story elementMain = (Story) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubId());
        elementMain.getRelatedTasks().remove(elementSub);
        elementSub.getRelatedStories().remove(elementMain);
    }
}
