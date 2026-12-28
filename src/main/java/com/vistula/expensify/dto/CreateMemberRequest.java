package com.vistula.expensify.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateMemberRequest {

    @NotBlank(message = "Member name is required")
    @Size(min = 1, max = 100, message = "Member name must be 1-100 characters")
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}