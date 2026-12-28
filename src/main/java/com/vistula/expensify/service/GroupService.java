package com.vistula.expensify.service;

import com.vistula.expensify.dto.CreateGroupRequest;
import com.vistula.expensify.dto.GroupResponse;
import com.vistula.expensify.exception.ResourceNotFoundException;
import com.vistula.expensify.model.Group;
import com.vistula.expensify.repository.GroupRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private static final String CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public GroupService(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    public List<GroupResponse> getAllGroups() {
        return groupRepository.findAll().stream()
                .map(GroupResponse::new)
                .toList();
    }

    public GroupResponse getGroupById(Long id) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        return new GroupResponse(group);
    }

    public GroupResponse createGroup(CreateGroupRequest request) {
        Group group = new Group(request.getName().trim(), generateUniqueCode());
        Group saved = groupRepository.save(group);
        return new GroupResponse(saved);
    }

    public GroupResponse updateGroup(Long id, CreateGroupRequest request) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        group.setName(request.getName().trim());
        return new GroupResponse(groupRepository.save(group));
    }

    public void deleteGroup(Long id) {
        if (!groupRepository.existsById(id)) {
            throw new ResourceNotFoundException("Group not found");
        }
        groupRepository.deleteById(id);
    }

    private String generateUniqueCode() {
        SecureRandom random = new SecureRandom();
        String code;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (groupRepository.findByCode(code).isPresent());
        return code;
    }
}