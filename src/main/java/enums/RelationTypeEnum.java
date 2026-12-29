package enums;

public enum RelationTypeEnum {
    FEATURE_STORY(ModelEnum.FEATURE, ModelEnum.STORY),
    STORY_TASK(ModelEnum.STORY, ModelEnum.TASK),
    STORY_DEFECT(ModelEnum.STORY, ModelEnum.DEFECT),
    PARENT_TASK(ModelEnum.TASK, ModelEnum.TASK),
    BLOCKS(ModelEnum.TASK, ModelEnum.TASK),
    RELATED_TO(ModelEnum.TASK, ModelEnum.TASK),
    DEFECT_FOUND(ModelEnum.TASK, ModelEnum.DEFECT),
    FIXES_DEFECT(ModelEnum.DEFECT, ModelEnum.TASK);

    private final ModelEnum modelMain;
    private final ModelEnum modelSub;

    RelationTypeEnum(ModelEnum modelMain, ModelEnum modelSub) {
        this.modelMain = modelMain;
        this.modelSub = modelSub;
    }

    public ModelEnum getMainModel() {
        return modelMain;
    }

    public ModelEnum getSubModel() {
        return modelSub;
    }
}




