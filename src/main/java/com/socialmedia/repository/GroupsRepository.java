package com.socialmedia.repository;

import com.socialmedia.entity.Groups;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupsRepository extends JpaRepository<Groups, Integer> {

    List<Groups> findByAdmin_UserID(Integer userId);

    List<Groups> findByGroupNameContainingIgnoreCase(String groupName);

    List<Groups> findAllByOrderByGroupIDAsc();

    List<Groups> findAllByOrderByGroupNameAsc();

    List<Groups> findAllByOrderByAdmin_UserIDAsc();
}