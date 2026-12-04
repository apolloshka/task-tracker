package service;

import enums.ModelEnum;
import model.Feature;
import storage.JsonStorage;

import java.util.Map;

public class FeatureService extends UniversalModelService<Feature> {
    public FeatureService(JsonStorage<Feature> storage) {
        super(storage);
    }

    @Override
    public ModelEnum getModelType() {
        return ModelEnum.FEATURE;
    }

    @Override
    public Map<ModelEnum, UniversalModelService<?>> getMap() {
        return Map.of(ModelEnum.FEATURE, this);
    }
}
