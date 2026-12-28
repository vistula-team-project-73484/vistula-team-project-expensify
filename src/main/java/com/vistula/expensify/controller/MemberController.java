package com.vistula.expensify.controller;

import com.vistula.expensify.dto.CreateMemberRequest;
import com.vistula.expensify.dto.MemberResponse;
import com.vistula.expensify.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public List<MemberResponse> getMembers(@PathVariable Long groupId) {
        return memberService.getMembers(groupId);
    }

    @PostMapping
    public ResponseEntity<MemberResponse> addMember(@PathVariable Long groupId,
                                                    @Valid @RequestBody CreateMemberRequest request) {
        MemberResponse created = memberService.addMember(groupId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{memberId}")
    public MemberResponse updateMember(@PathVariable Long groupId, @PathVariable Long memberId,
                                       @Valid @RequestBody CreateMemberRequest request) {
        return memberService.updateMember(groupId, memberId, request);
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> deleteMember(@PathVariable Long groupId, @PathVariable Long memberId) {
        memberService.deleteMember(groupId, memberId);
        return ResponseEntity.noContent().build();
    }
}