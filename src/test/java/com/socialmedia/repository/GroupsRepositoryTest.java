package com.socialmedia.repository;

import com.socialmedia.entity.Groups;
import com.socialmedia.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class GroupsRepositoryTest {

    @Autowired
    private GroupsRepository groupsRepository;

    @Test
    void saveGroup_success() {
        User user = new User();
        user.setUserID(1);

        Groups group = new Groups();
        group.setGroupID(1);
        group.setGroupName("Test Group");
        group.setAdmin(user);

        Groups saved = groupsRepository.save(group);

        assertNotNull(saved);
        assertEquals("Test Group", saved.getGroupName());
    }

    @Test
    void findById_success() {
        User user = new User();
        user.setUserID(1);

        Groups group = new Groups();
        group.setGroupID(2);
        group.setGroupName("Find Test");
        group.setAdmin(user);

        groupsRepository.save(group);

        Groups found = groupsRepository.findById(2).orElse(null);

        assertNotNull(found);
        assertEquals("Find Test", found.getGroupName());
    }
}