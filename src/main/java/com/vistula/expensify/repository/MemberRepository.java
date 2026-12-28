package com.vistula.expensify.repository;

import com.vistula.expensify.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByGroupId(Long groupId);
    boolean existsByGroupIdAndNameIgnoreCase(Long groupId, String name);
}