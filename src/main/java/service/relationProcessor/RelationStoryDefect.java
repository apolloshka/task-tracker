package service.relationProcessor;

import model.Defect;
import model.Relation;
import model.Story;
import service.UniversalModelService;

public class RelationStoryDefect implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Story elementMain = (Story) serviceMain.findById(relation.getMainId());
        Defect elementSub = (Defect) serviceSub.findById(relation.getSubId());
        elementMain.addRelatedElement(elementMain.getRelatedDefects(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedStories(), elementMain);
    }

    @Override
    public void deleteLinkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Story elementMain = (Story) serviceMain.findById(relation.getMainId());
        Defect elementSub = (Defect) serviceSub.findById(relation.getSubId());
        elementMain.getRelatedDefects().remove(elementSub);
        elementSub.getRelatedStories().remove(elementMain);
    }
}
