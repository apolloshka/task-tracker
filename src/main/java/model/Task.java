package model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.HashSet;
import java.util.Set;

public class Task extends Element implements Relationable {
    private final Set<Task> tasks = new HashSet<>();
    private final Set<Story> stories = new HashSet<>();
    private final Set<Defect> defects = new HashSet<>();

    public Task(String title, String description) {
        super(title, description);
    }

    public Task() {
    }

    @JsonIgnore
    public Set<Task> getRelatedTasks() {
        return tasks;
    }

    @JsonIgnore
    public Set<Story> getRelatedStories() {
        return stories;
    }

    @JsonIgnore
    public Set<Defect> getRelatedDefects() {
        return defects;
    }
}
