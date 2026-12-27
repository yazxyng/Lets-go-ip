package com.letsgoip.school;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class FieldTest {

    @Test
    void 학과_이름으로_분야를_나눈다() {
        assertThat(fields("소프트웨어개발과")).containsExactly(Field.SOFTWARE);
        assertThat(fields("AI 소프트웨어과")).containsExactly(Field.SOFTWARE);
        assertThat(fields("보건간호과")).containsExactly(Field.HEALTH);
        assertThat(fields("부사관과")).containsExactly(Field.SAFETY);
        assertThat(fields("기관과")).containsExactly(Field.TRANSPORT);
    }

    @Test
    void 한_학과가_여러_분야에_들어갈_수_있다() {
        assertThat(fields("카페경영과")).containsExactly(Field.COOKING, Field.BUSINESS);
        assertThat(fields("로봇전기과")).containsExactly(Field.ROBOT, Field.ELECTRICITY);
    }

    @Test
    void 비슷한_말에_속지_않는다() {
        assertThat(fields("컴퓨터응용기계과")).containsExactly(Field.MACHINE);
        assertThat(fields("반려동물미용과")).containsExactly(Field.AGRICULTURE);
        assertThat(fields("스마트팜도시농업과")).containsExactly(Field.AGRICULTURE);
    }

    private List<Field> fields(String department) {
        return Arrays.stream(Field.values()).filter(field -> field.matches(department)).toList();
    }
}
