package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.group;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.groupDto;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.studentDto;

import java.util.HashMap;
import java.util.Map;

import javax.validation.ConstraintValidatorContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.test.util.ReflectionTestUtils;

import ua.com.foxminded.task.domain.dto.GroupDto;
import ua.com.foxminded.task.service.GroupService;
import ua.com.foxminded.task.validation.validator.PropertyUniqueValidator;
import ua.com.foxminded.task.validation.validator.property.unique.Command;
import ua.com.foxminded.task.validation.validator.property.unique.impl.GroupCommand;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class P5PropertyUniqueValidatorGroupCommandPairTest {

    @Mock
    private Logger logger;
    @Mock
    private GroupService groupService;
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private ConstraintValidatorContext context;

    private PropertyUniqueValidator validator;

    @BeforeEach
    void setUp() {
        Map<String, Command> commands = new HashMap<>();
        commands.put(GroupDto.class.getName(), new GroupCommand(groupService));
        validator = new PropertyUniqueValidator();
        ReflectionTestUtils.setField(validator, "uniqueValidationCommandMap", commands);
        ReflectionTestUtils.setField(validator, "logger", logger);
        ReflectionTestUtils.setField(validator, "message", "Title must be unique");
        ReflectionTestUtils.setField(validator, "fieldError", "title");
        ReflectionTestUtils.setField(validator, "nameProperty", "title");

        when(groupService.findByTitle("KB-99")).thenReturn(null);
        when(groupService.findByTitle("KB-21")).thenReturn(group(3, "KB-21", 2021));
    }

    @Test
    @DisplayName("C14 a title that does not exist yet is valid")
    void c14NewTitleIsValid() {
        assertTrue(validator.isValid(groupDto(0, "KB-99", 2026), context));
        verify(groupService, times(1)).findByTitle("KB-99");
    }

    @Test
    @DisplayName("C14 keeping the same title while editing the same group is valid")
    void c14SameGroupSameTitleIsValid() {
        assertTrue(validator.isValid(groupDto(3, "KB-21", 2021), context));
        verify(context, never()).disableDefaultConstraintViolation();
    }

    @Test
    @DisplayName("C15 a title owned by another group is rejected with a violation on 'title'")
    void c15DuplicateTitleIsInvalid() {
        assertFalse(validator.isValid(groupDto(0, "KB-21", 2026), context));
        verify(context).disableDefaultConstraintViolation();
        verify(context.buildConstraintViolationWithTemplate("Title must be unique")).addPropertyNode("title");
    }

    @Test
    @DisplayName("C15 a DTO type with no registered command is accepted and GroupCommand is never used")
    void c15UnregisteredTypeIsIgnored() {
        ReflectionTestUtils.setField(validator, "nameProperty", "firstName");

        assertTrue(validator.isValid(studentDto(0, "Ann", "Lee", 1), context));
        verify(groupService, never()).findByTitle(anyString());
    }
}
