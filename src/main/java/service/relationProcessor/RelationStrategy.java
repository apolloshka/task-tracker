package service.relationProcessor;

import model.Relation;
import service.UniversalModelService;

public interface RelationStrategy {
    void linkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub);

    void deleteLinkElements(Relation relation, UniversalModelService<?> serviceMain, UniversalModelService<?> serviceSub);
}
