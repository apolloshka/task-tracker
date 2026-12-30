package enums;

public enum ModelEnum {
    TASK(1, "Задачи"),
    STORY(2, "Истории"),
    DEFECT(3, "Дефекты"),
    FEATURE(4, "Фичи");
    private final String name;
    private final int command;

    ModelEnum(int command, String name) {
        this.command = command;
        this.name = name;
    }

    public int getCommand() {
        return command;
    }

    public String getName() {
        return name;
    }
}
