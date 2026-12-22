package service.relationProcessor;

import model.Element;

public interface RelationStrategy<M extends Element, S extends Element> {
    boolean linkElements(M elementMain, S elementSub);

    boolean deleteLinkElements(M elementMain, S elementSub);
}
