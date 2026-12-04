package service;

import enums.ModelEnum;
import model.Defect;
import storage.JsonStorage;

import java.util.Map;

public class DefectService extends UniversalModelService<Defect> {
    public DefectService(JsonStorage<Defect> storage) {
        super(storage);
    }

    @Override
    public ModelEnum getModelType() {
        return ModelEnum.DEFECT;
    }

    @Override
    public Map<ModelEnum, UniversalModelService<?>> getMap() {
        return Map.of(ModelEnum.DEFECT, this);
    }
}
