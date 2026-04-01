package com.socialmedia.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GroupControllerDTOTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void validDTO_shouldPass() {
        GroupControllerDTO dto = new GroupControllerDTO();
        dto.setGroupName("Valid Group");
        dto.setAdminID(1);

        Set<ConstraintViolation<GroupControllerDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void blankGroupName_shouldFail() {
        GroupControllerDTO dto = new GroupControllerDTO();
        dto.setGroupName(""); // invalid
        dto.setAdminID(1);

        Set<ConstraintViolation<GroupControllerDTO>> violations =
                validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    @Test
    void nullGroupName_shouldFail() {
        GroupControllerDTO dto = new GroupControllerDTO();
        dto.setGroupName(null);
        dto.setAdminID(1);

        Set<ConstraintViolation<GroupControllerDTO>> violations =
                validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    @Test
    void nullAdminID_shouldFail() {
        GroupControllerDTO dto = new GroupControllerDTO();
        dto.setGroupName("Test Group");
        dto.setAdminID(null); // invalid

        Set<ConstraintViolation<GroupControllerDTO>> violations =
                validator.validate(dto);

        assertFalse(violations.isEmpty());
    }
}