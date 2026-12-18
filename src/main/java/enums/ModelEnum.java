package enums;

import java.util.HashMap;
import java.util.Map;

public enum ModelEnum {
    TASK(1, "Задачи"),
    STORY(2, "Истории"),
    DEFECT(3, "Дефекты"),
    FEATURE(4, "Фичи");
    private final String name;
    private final int command;
    private static final Map<Integer, ModelEnum> commandMap = new HashMap<>();

    static {
        for (ModelEnum model : ModelEnum.values()) {
            commandMap.put(model.command, model);
        }
    }

    ModelEnum(int command, String name) {
        this.command = command;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    //TODO подумать над названием
    public static ModelEnum getEnum(int command) {
        return commandMap.get(command);
    }
}
