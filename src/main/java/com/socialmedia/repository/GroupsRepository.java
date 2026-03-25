package com.socialmedia.repository;

import com.socialmedia.entity.Groups;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupsRepository extends JpaRepository<Groups, Integer> {

    @Query(value = "SELECT g.groupID AS groupID, g.groupName AS groupName, g.adminID AS adminID FROM `Groups` g ORDER BY g.groupID", nativeQuery = true)
    List<Groups> findAllExact();

    @Query(value = "SELECT g.groupID AS groupID, g.groupName AS groupName, g.adminID AS adminID FROM `Groups` g WHERE g.groupID = :id", nativeQuery = true)
    Optional<Groups> findByGroupIdExact(@Param("id") Integer id);

    @Query(value = "SELECT g.groupID AS groupID, g.groupName AS groupName, g.adminID AS adminID FROM `Groups` g WHERE g.adminID = :adminId ORDER BY g.groupID", nativeQuery = true)
    List<Groups> findByAdminID(@Param("adminId") Integer adminId);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE `Groups` SET groupName = :groupName, adminID = :adminId WHERE groupID = :id", nativeQuery = true)
    int updateGroupExact(@Param("id") Integer id,
                         @Param("groupName") String groupName,
                         @Param("adminId") Integer adminId);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "DELETE FROM `Groups` WHERE groupID = :id", nativeQuery = true)
    int deleteGroupExact(@Param("id") Integer id);
}
