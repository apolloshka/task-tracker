package service.relationProcessor;

import model.Relation;
import model.Story;
import model.Task;
import service.UniversalModelService;

public class RelationStoryTask implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Story elementMian = (Story) serviceMain.findById(relation.getMainId());
        Task elementSub = (Task) serviceSub.findById(relation.getSubordinateId());
        elementMian.addRelatedElement(elementMian.getRelatedTasks(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedStories(), elementMian);
    }
}
