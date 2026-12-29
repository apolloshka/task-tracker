package config;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Relation;
import repository.JsonStorage;
import service.RelationService;

import java.util.List;

import static config.MapperConfig.getMapper;

public final class RelationServiceConfig {
    private static final String RELATIONS_JSON = "relations.json";
    private static final JsonStorage<Relation> storage = new JsonStorage<>(getMapper(), RELATIONS_JSON, new TypeReference<List<Relation>>() {
    });
    private static final RelationService relationService = new RelationService(storage);

    private RelationServiceConfig() {
    }

    public static RelationService getRelationService() {
        return relationService;
    }
}
