package com.letsgoip.school;

import com.letsgoip.global.ApiException;
import com.letsgoip.user.SchoolType;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SchoolService {

    static final int MAX_PAGE_SIZE = 50;

    private final SchoolStore schoolStore;

    /** 값이 없는 조건은 쓰지 않는다. 검색어는 학교 이름과 학과에서 찾고, 띄어쓰기와 대소문자를 구분하지 않는다. */
    public SchoolSearchResponse search(String keyword, SchoolType type, SchoolCategory category, Field field,
                                       String region, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "한 번에 " + MAX_PAGE_SIZE + "개까지 볼 수 있어요.");
        }
        String word = normalize(keyword);
        List<School> found = schoolStore.findAll().stream()
                .filter(school -> normalize(school.name()).contains(word)
                        || school.departments().stream().anyMatch(name -> normalize(name).contains(word)))
                .filter(school -> type == null || school.type() == type)
                .filter(school -> category == null || school.category() == category)
                .filter(school -> field == null || school.hasField(field))
                .filter(school -> region == null || region.isBlank() || school.region().equals(region.strip()))
                .toList();
        List<SchoolSummary> schools = found.stream()
                .skip((long) page * size)
                .limit(size)
                .map(SchoolSummary::from)
                .toList();
        return new SchoolSearchResponse(found.size(), schools);
    }

    /** 분야 버튼에 쓴다. */
    public List<FieldResponse> getFields() {
        return Arrays.stream(Field.values())
                .map(field -> new FieldResponse(field, field.getLabel(),
                        schoolStore.findAll().stream().filter(school -> school.hasField(field)).count()))
                .toList();
    }

    public School get(Long id) {
        return schoolStore.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "학교를 찾지 못했어요."));
    }

    private String normalize(String text) {
        return text == null ? "" : text.replaceAll("\\s", "").toLowerCase(Locale.ROOT);
    }
}
