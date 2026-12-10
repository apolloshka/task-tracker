package service.relationProcessor;

import model.Feature;
import model.Relation;
import model.Story;
import service.UniversalModelService;

public class RelationFeatureStory implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Feature elementMian = (Feature) serviceMain.findById(relation.getMainId());
        Story elementSub = (Story) serviceSub.findById(relation.getSubordinateId());
        elementMian.addRelatedElement(elementMian.getRelatedStories(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedFeatures(), elementMian);
    }
}
