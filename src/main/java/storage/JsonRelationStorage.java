package storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.Relation;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class JsonRelationStorage {
    private final ObjectMapper mapper;
    private static final String RELATIONS_JSON = "relations.json";

    public JsonRelationStorage(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void saveRelations(List<Relation> relations) throws IOException {
        mapper.writeValue(new File(RELATIONS_JSON), relations);
    }

    public List<Relation> load() throws IOException {
        return mapper.readValue(new File(RELATIONS_JSON), new TypeReference<List<Relation>>() {
        });
    }
}
