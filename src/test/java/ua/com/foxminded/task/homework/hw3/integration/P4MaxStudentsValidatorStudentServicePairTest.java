package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.studentDto;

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

import ua.com.foxminded.task.dao.GroupRepository;
import ua.com.foxminded.task.dao.StudentRepository;
import ua.com.foxminded.task.service.impl.StudentServiceImpl;
import ua.com.foxminded.task.validation.validator.MaxStudentsInGroupLimitValidator;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class P4MaxStudentsValidatorStudentServicePairTest {

    private static final int LIMIT = 3;

    @Mock
    private Logger logger;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private GroupRepository groupRepository;
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private ConstraintValidatorContext context;

    private MaxStudentsInGroupLimitValidator validator;

    @BeforeEach
    void setUp() {
        validator = new MaxStudentsInGroupLimitValidator();
        ReflectionTestUtils.setField(validator, "studentService", new StudentServiceImpl(logger, studentRepository, groupRepository));
        ReflectionTestUtils.setField(validator, "limit", LIMIT);
        ReflectionTestUtils.setField(validator, "message", "Group is full");
        ReflectionTestUtils.setField(validator, "fieldName", "groupId");

        when(studentRepository.countByGroupId(1)).thenReturn(3L);
        when(studentRepository.countByGroupId(2)).thenReturn(0L);
        when(studentRepository.countByGroupId(4)).thenReturn(5L);
        when(studentRepository.countByGroupId(5)).thenReturn(1L);
        when(studentRepository.existsStudentByIdAndGroupId(5, 1)).thenReturn(true);
        when(studentRepository.existsStudentByIdAndGroupId(6, 1)).thenReturn(false);
        when(studentRepository.existsStudentByIdAndGroupId(7, 4)).thenReturn(false);
        when(studentRepository.existsStudentByIdAndGroupId(0, 1)).thenReturn(false);
    }

    @Test
    @DisplayName("C11 group below the limit is valid and membership is not checked")
    void c11BelowLimitIsValid() {
        assertFalse(validator.isValid(studentDto(0, "Ann", "Lee", 5), context));
        verify(studentRepository, never()).existsStudentByIdAndGroupId(anyInt(), anyInt());
    }

    @Test
    @DisplayName("C11 empty group (count 0) is valid and no violation is built")
    void c11EmptyGroupIsValid() {
        assertTrue(validator.isValid(studentDto(0, "Ann", "Lee", 2), context));
        verify(context, never()).disableDefaultConstraintViolation();
    }

    @Test
    @DisplayName("C12 full group is valid for a student who is already a member")
    void c12FullGroupExistingMemberIsValid() {
        assertTrue(validator.isValid(studentDto(5, "Ann", "Lee", 1), context));
        verify(studentRepository, times(1)).existsStudentByIdAndGroupId(5, 1);
    }

    @Test
    @DisplayName("C12 full group rejects a student from another group and builds a violation")
    void c12FullGroupOutsiderIsInvalid() {
        assertFalse(validator.isValid(studentDto(6, "Bob", "Kim", 1), context));
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("Group is full");
    }

    @Test
    @DisplayName("C13 group above the limit rejects a non-member")
    void c13OverLimitIsInvalid() {
        assertFalse(validator.isValid(studentDto(7, "Cid", "Ray", 4), context));
    }

    @Test
    @DisplayName("C13 a brand-new student (id=0) cannot join a full group")
    void c13NewStudentFullGroupIsInvalid() {
        assertFalse(validator.isValid(studentDto(0, "New", "One", 1), context));
        verify(context.buildConstraintViolationWithTemplate("Group is full").addPropertyNode("groupId")).addConstraintViolation();
    }
}
