package service;

import enums.ModelEnum;
import model.Feature;
import repository.JsonStorage;

public class FeatureService extends UniversalModelService<Feature> {
    public FeatureService(JsonStorage<Feature> storage) {
        super(storage);
    }

    @Override
    public ModelEnum getModelType() {
        return ModelEnum.FEATURE;
    }

    @Override
    public Feature getElement() {
        return new Feature();
    }
}
