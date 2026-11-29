package com.dfedorino.coursemanagement.dto.course;

import java.util.Set;

public record ReplaceCourseTagsRequest(Set<Long> tagIds) {}