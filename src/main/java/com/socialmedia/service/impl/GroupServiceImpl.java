package com.socialmedia.service.impl;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.entity.Groups;
import com.socialmedia.service.GroupService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Service
public class GroupServiceImpl implements GroupService {

    private static final String SELECT_ALL_SQL = "SELECT `groupID`, `groupName`, `adminID` FROM `Groups` ORDER BY `groupID`";
    private static final String SELECT_BY_ID_SQL = "SELECT `groupID`, `groupName`, `adminID` FROM `Groups` WHERE `groupID` = ?";
    private static final String INSERT_SQL = "INSERT INTO `Groups` (`groupName`, `adminID`) VALUES (?, ?)";
    private static final String UPDATE_SQL = "UPDATE `Groups` SET `groupName` = ?, `adminID` = ? WHERE `groupID` = ?";
    private static final String DELETE_SQL = "DELETE FROM `Groups` WHERE `groupID` = ?";
    private static final String SELECT_LATEST_MATCH_SQL = "SELECT `groupID`, `groupName`, `adminID` FROM `Groups` WHERE `groupName` <=> ? AND `adminID` <=> ? ORDER BY `groupID` DESC LIMIT 1";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Groups> groupRowMapper = (rs, rowNum) -> {
        Groups group = new Groups();
        group.setGroupID(rs.getInt("groupID"));
        group.setGroupName(rs.getString("groupName"));

        int adminId = rs.getInt("adminID");
        group.setAdminID(rs.wasNull() ? null : adminId);
        return group;
    };

    public GroupServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Groups> getAllGroups() {
        return jdbcTemplate.query(SELECT_ALL_SQL, groupRowMapper);
    }

    @Override
    public Groups getGroupById(Integer id) {
        List<Groups> groups = jdbcTemplate.query(SELECT_BY_ID_SQL, groupRowMapper, id);
        if (groups.isEmpty()) {
            throw new RuntimeException("Group not found with id: " + id);
        }
        return groups.get(0);
    }

    @Override
    public Groups createGroup(GroupControllerDTO dto) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int insertedRows = jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, dto.getGroupName());
            if (dto.getAdminID() != null) {
                statement.setInt(2, dto.getAdminID());
            } else {
                statement.setNull(2, java.sql.Types.INTEGER);
            }
            return statement;
        }, keyHolder);

        if (insertedRows == 0) {
            throw new RuntimeException("Unable to create group.");
        }

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            return getGroupById(generatedId.intValue());
        }

        List<Groups> groups = jdbcTemplate.query(SELECT_LATEST_MATCH_SQL, groupRowMapper, dto.getGroupName(), dto.getAdminID());
        if (groups.isEmpty()) {
            throw new RuntimeException("Group created, but the new record could not be loaded.");
        }
        return groups.get(0);
    }

    @Override
    public Groups updateGroup(Integer id, GroupControllerDTO dto) {
        int updatedRows = jdbcTemplate.update(UPDATE_SQL, dto.getGroupName(), dto.getAdminID(), id);
        if (updatedRows == 0) {
            throw new RuntimeException("Group not found with id: " + id);
        }
        return getGroupById(id);
    }

    @Override
    public void deleteGroup(Integer id) {
        int deletedRows = jdbcTemplate.update(DELETE_SQL, id);
        if (deletedRows == 0) {
            throw new RuntimeException("Group not found with id: " + id);
        }
    }
}
