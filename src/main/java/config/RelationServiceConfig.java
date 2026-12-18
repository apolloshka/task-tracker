package config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.Relation;
import service.RelationService;
import storage.JsonStorage;

import java.util.List;

import static config.MapperConfig.getMapper;

public final class RelationServiceConfig {
    private static final RelationService relationService;
    private static final ObjectMapper mapper = getMapper();
    private static final String RELATIONS_JSON = "relations.json";

    private RelationServiceConfig() {
    }

    static {
        JsonStorage<Relation> jsonRelationsStorage = new JsonStorage<>(mapper, RELATIONS_JSON, new TypeReference<List<Relation>>() {
        });
        relationService = new RelationService(jsonRelationsStorage);
    }

    public static RelationService getRelationService() {
        return relationService;
    }
}
