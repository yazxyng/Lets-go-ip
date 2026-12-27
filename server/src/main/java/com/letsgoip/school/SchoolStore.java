package com.letsgoip.school;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** 학교 정보는 바뀌지 않고 양이 적어서 DB 대신 메모리에 둔다. */
@Component
public class SchoolStore {

    private final List<School> schools;
    private final Map<Long, School> schoolsById;

    public SchoolStore(JsonMapper jsonMapper) throws IOException {
        try (InputStream file = new ClassPathResource("data/schools.json").getInputStream()) {
            schools = List.copyOf(jsonMapper.readValue(file, new TypeReference<List<School>>() {
            }));
        }
        schoolsById = schools.stream().collect(Collectors.toUnmodifiableMap(School::id, Function.identity()));
    }

    /** 이름순으로 정렬되어 있다. */
    public List<School> findAll() {
        return schools;
    }

    public Optional<School> findById(Long id) {
        return Optional.ofNullable(schoolsById.get(id));
    }
}
