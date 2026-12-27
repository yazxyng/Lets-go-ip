package com.letsgoip.school;

import com.letsgoip.user.SchoolType;
import java.util.List;

public record SchoolSummary(Long id, String name, SchoolType type, SchoolCategory category, String region,
                            String address, List<String> departments) {

    public static SchoolSummary from(School school) {
        return new SchoolSummary(school.id(), school.name(), school.type(), school.category(), school.region(),
                school.address(), school.departments());
    }
}
