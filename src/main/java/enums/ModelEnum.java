package enums;

public enum ModelEnum {
    FEATURE("Фичи"),
    STORY("Истории"),
    DEFECT("Дефекты"),
    TASK("Задачи");
    private final String name;

    ModelEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
