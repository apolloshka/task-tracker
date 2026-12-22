package service.relationProcessor;

import model.Feature;
import model.Story;

public class RelationFeatureStory implements RelationStrategy<Feature, Story> {
    @Override
    public boolean linkElements(Feature elementMain, Story elementSub) {
        elementMain.addRelatedElement(elementMain.getRelatedStories(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedFeatures(), elementMain);
        return true;
    }

    @Override
    public boolean deleteLinkElements(Feature elementMain, Story elementSub) {
        elementMain.getRelatedStories().remove(elementSub);
        elementSub.getRelatedFeatures().remove(elementMain);
        return true;
    }
}
