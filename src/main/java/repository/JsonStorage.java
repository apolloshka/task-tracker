package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import exception.InvalidJsonException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class JsonStorage<T> {
    private final ObjectMapper mapper;
    private final String fileName;
    private final TypeReference<List<T>> typeReference;
    private static final ResourceBundle messages = ResourceBundle.getBundle("messages");

    public JsonStorage(ObjectMapper mapper, String fileName, TypeReference<List<T>> typeReference) {
        this.mapper = mapper;
        this.fileName = fileName;
        this.typeReference = typeReference;
    }

    public void save(List<T> elements) throws IOException {
        mapper.writeValue(new File(fileName), elements);
    }

    public List<T> load() throws IOException {
        try {
            List<T> elements = mapper.readValue(new File(fileName), typeReference);
            if (null == elements) {
                return new ArrayList<>();
            }
            if (elements.contains(null)) {
                throw new InvalidJsonException(messages.getString("error.json"));
            }
            return elements;
        } catch (JsonMappingException e) {
            throw new InvalidJsonException(messages.getString("error.json"));
        }
    }
}
