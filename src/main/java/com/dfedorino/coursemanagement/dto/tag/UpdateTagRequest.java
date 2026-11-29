package com.dfedorino.coursemanagement.dto.tag;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateTagRequest(
    @Size(max = 255)
    @Pattern(regexp = ".*\\S.*")
    String name
) {

}
