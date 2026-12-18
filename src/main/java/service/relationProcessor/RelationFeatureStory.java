package service.relationProcessor;

import model.Feature;
import model.Relation;
import model.Story;
import service.UniversalModelService;

public class RelationFeatureStory implements RelationStrategy {
    @Override
    public void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Feature elementMain = (Feature) serviceMain.findById(relation.getMainId());
        Story elementSub = (Story) serviceSub.findById(relation.getSubId());
        elementMain.addRelatedElement(elementMain.getRelatedStories(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedFeatures(), elementMain);
    }

    @Override
    public void deleteLinkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub) {
        Feature elementMain = (Feature) serviceMain.findById(relation.getMainId());
        Story elementSub = (Story) serviceSub.findById(relation.getSubId());
        elementMain.getRelatedStories().remove(elementSub);
        elementSub.getRelatedFeatures().remove(elementMain);
    }
}
