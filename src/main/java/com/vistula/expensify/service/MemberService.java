package com.vistula.expensify.service;

import com.vistula.expensify.dto.CreateMemberRequest;
import com.vistula.expensify.dto.MemberResponse;
import com.vistula.expensify.exception.ResourceNotFoundException;
import com.vistula.expensify.model.Group;
import com.vistula.expensify.model.Member;
import com.vistula.expensify.repository.GroupRepository;
import com.vistula.expensify.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final GroupRepository groupRepository;

    public MemberService(MemberRepository memberRepository, GroupRepository groupRepository) {
        this.memberRepository = memberRepository;
        this.groupRepository = groupRepository;
    }

    public List<MemberResponse> getMembers(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group not found");
        }
        return memberRepository.findByGroupId(groupId).stream()
                .map(MemberResponse::new)
                .toList();
    }

    public MemberResponse addMember(Long groupId, CreateMemberRequest request) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        String name = request.getName().trim();
        if (memberRepository.existsByGroupIdAndNameIgnoreCase(groupId, name)) {
            throw new IllegalArgumentException("A member with this name already exists in the group");
        }

        Member member = new Member(name, group);
        return new MemberResponse(memberRepository.save(member));
    }

    public MemberResponse updateMember(Long groupId, Long memberId, CreateMemberRequest request) {
        Member member = memberRepository.findById(memberId)
                .filter(m -> m.getGroup().getId().equals(groupId))
                .orElseThrow(() -> new ResourceNotFoundException("Member not found in this group"));

        String name = request.getName().trim();
        if (memberRepository.existsByGroupIdAndNameIgnoreCase(groupId, name)
                && !member.getName().equalsIgnoreCase(name)) {
            throw new IllegalArgumentException("A member with this name already exists in the group");
        }

        member.setName(name);
        return new MemberResponse(memberRepository.save(member));
    }

    public void deleteMember(Long groupId, Long memberId) {
        Member member = memberRepository.findById(memberId)
                .filter(m -> m.getGroup().getId().equals(groupId))
                .orElseThrow(() -> new ResourceNotFoundException("Member not found in this group"));

        memberRepository.delete(member);
    }
}