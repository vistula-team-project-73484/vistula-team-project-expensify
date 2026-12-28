package com.vistula.expensify.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateGroupRequest {

    @NotBlank(message = "Group name is required")
    @Size(min = 2, max = 100, message = "Group name must be 2-100 characters")
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}