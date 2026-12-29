package model;

import java.util.Collection;

public interface Relationable {
    default <T extends Element> void addRelatedElement(Collection<T> collection, T element) {
        collection.add(element);
    }
}
