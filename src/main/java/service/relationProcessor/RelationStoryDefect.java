package service.relationProcessor;

import model.Defect;
import model.Story;

public class RelationStoryDefect implements RelationStrategy<Story, Defect> {
    @Override
    public boolean linkElements(Story elementMain, Defect elementSub) {
        elementMain.addRelatedElement(elementMain.getRelatedDefects(), elementSub);
        elementSub.addRelatedElement(elementSub.getRelatedStories(), elementMain);
        return true;
    }

    @Override
    public boolean deleteLinkElements(Story elementMain, Defect elementSub) {
        elementMain.getRelatedDefects().remove(elementSub);
        elementSub.getRelatedStories().remove(elementMain);
        return true;
    }
}
