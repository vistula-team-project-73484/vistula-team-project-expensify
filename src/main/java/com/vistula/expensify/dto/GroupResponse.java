package com.vistula.expensify.dto;

import com.vistula.expensify.model.Group;

public class GroupResponse {
    private Long id;
    private String name;
    private String code;
    private long memberCount;

    public GroupResponse(Group group) {
        this.id = group.getId();
        this.name = group.getName();
        this.code = group.getCode();
        this.memberCount = group.getMembers().size();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public long getMemberCount() { return memberCount; }
}