package service;

import enums.ModelEnum;
import exception.ElementNotFoundException;
import exception.InvalidElementException;
import exception.InvalidJsonException;
import model.Element;
import storage.JsonStorage;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public abstract class UniversalModelService<T extends Element> implements OperationsService<T> {
    private final List<T> elements = new ArrayList<>();
    private int id = 1;
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");
    private final JsonStorage<T> storage;
    private boolean loadedElement = false;

    public UniversalModelService(JsonStorage<T> storage) {
        this.storage = storage;
    }

    public void add(T element) {
        validateLoad();
        validateTitle(element.getTitle());
        element.setId(id);
        id++;
        elements.add(element);
    }

    public void validateTitle(String title) {
        if (null == title || title.isBlank()) {
            throw new InvalidElementException(messages.getString("element.title.empty"));
        }
    }

    public void validateDescription(String description) {
        if (null == description || description.isBlank()) {
            throw new InvalidElementException(messages.getString("element.description.empty"));
        }
    }

    public void delete(int id) {
        validateLoad();
        T element = findById(id);
        elements.remove(element);
    }

    public void update(int id, String newTitle, String newDescription) {
        validateLoad();
        T element = findById(id);
        validateUpdate(newTitle, newDescription);
        if (newTitle != null) {
            element.setTitle(newTitle.trim());
        }
        if (newDescription != null) {
            element.setDescription(newDescription.trim());
        }
    }

    private void validateUpdate(String newTitle, String newDescription) {
        if (null == newTitle && null == newDescription) {
            throw new InvalidElementException(messages.getString("element.update.empty"));
        }
        if (null != newTitle) {
            validateTitle(newTitle);
        }
        if (null != newDescription) {
            validateDescription(newDescription);
        }
    }

    public T findById(int id) {
        validateLoad();
        for (T element : elements) {
            if (element.getId() == id) {
                return element;
            }
        }
        throw new ElementNotFoundException(getModelType().getName(), id);
    }

    public List<T> findByTitle(String title) {
        validateLoad();
        if (title == null || title.isBlank()) {
            throw new InvalidElementException(messages.getString("element.search.empty"));
        }
        List<T> foundElements = new ArrayList<>();
        for (T element : elements) {
            if (element.getTitle().contains(title)) {
                foundElements.add(element);
            }
        }
        return foundElements;
    }

    public List<T> getAll() {
        validateLoad();
        return new ArrayList<>(elements);
    }

    public void load() throws IOException {
        loadedElement = false;
        List<T> loadedElements = storage.load();
        int nextId = 1;
        for (T element : loadedElements) {
            if (null == element.getTitle()) {
                throw new InvalidJsonException(MessageFormat.format(messages.getString("element.load.title.missing"), getModelType().getName(), element.getId()));
            }
            if (element.getId() >= nextId) {
                nextId = element.getId() + 1;
            }
        }
        elements.addAll(loadedElements);
        id = nextId;
        loadedElement = true;
    }

    private void validateLoad() {
        if (! loadedElement) {
            throw new InvalidJsonException(messages.getString("error.json"));
        }
    }

    public void save() throws IOException {
        validateLoad();
        storage.save(elements);
    }

    public abstract ModelEnum getModelType();

    public abstract Element getElement();
}
