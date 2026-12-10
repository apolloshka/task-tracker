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
    private final ModelEnum modelEnumMain;
    private final ModelEnum modelEnumSub;

    RelationTypeEnum(ModelEnum modelEnumMain, ModelEnum modelEnumSub) {
        this.modelEnumMain = modelEnumMain;
        this.modelEnumSub = modelEnumSub;
    }

    //TODO нейминги!
    public final ModelEnum getModelEnumMain() {
        return modelEnumMain;
    }

    public final ModelEnum getModelEnumSub() {
        return modelEnumSub;
    }
}




