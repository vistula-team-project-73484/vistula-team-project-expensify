package com.vistula.expensify.dto;

import com.vistula.expensify.model.Member;

public class MemberResponse {
    private Long id;
    private String name;
    private Long groupId;

    public MemberResponse(Member member) {
        this.id = member.getId();
        this.name = member.getName();
        this.groupId = member.getGroup().getId();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Long getGroupId() { return groupId; }
}