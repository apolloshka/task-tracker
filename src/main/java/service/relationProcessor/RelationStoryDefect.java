package service.relationProcessor;

import model.Defect;
import model.Relation;
import model.Story;
import service.UniversalModelService;

public class RelationStoryDefect implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Story elementMian = (Story) serviceMain.findById(relation.getMainId());
        Defect elementSub = (Defect) serviceSub.findById(relation.getSubordinateId());
        elementMian.addRelatedElement(elementMian.getRelatedDefects(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedStories(), elementMian);
    }
}
