package service;

import enums.ModelEnum;
import model.Defect;
import repository.JsonStorage;

public class DefectService extends UniversalModelService<Defect> {
    public DefectService(JsonStorage<Defect> storage) {
        super(storage);
    }

    @Override
    public ModelEnum getModelType() {
        return ModelEnum.DEFECT;
    }

    @Override
    public Defect getElement() {
        return new Defect();
    }
}
