package config;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Relation;
import repository.JsonStorage;

import java.util.List;

import static config.MapperConfig.getMapper;

public final class RelationServiceConfig {
    private static final String RELATIONS_JSON = "relations.json";

    private RelationServiceConfig() {
    }

    public static JsonStorage<Relation> createStorage() {
        return new JsonStorage<>(getMapper(), RELATIONS_JSON, new TypeReference<List<Relation>>() {
        });
    }
}
