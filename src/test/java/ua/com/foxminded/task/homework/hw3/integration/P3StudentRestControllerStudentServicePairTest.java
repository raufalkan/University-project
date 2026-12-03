package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.group;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.student;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.studentDto;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.persistence.EntityNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.dao.DataIntegrityViolationException;

import ua.com.foxminded.task.controller.rest.StudentController;
import ua.com.foxminded.task.dao.GroupRepository;
import ua.com.foxminded.task.dao.StudentRepository;
import ua.com.foxminded.task.dao.exception.EntityNotValidException;
import ua.com.foxminded.task.domain.Group;
import ua.com.foxminded.task.domain.Student;
import ua.com.foxminded.task.domain.dto.StudentDto;
import ua.com.foxminded.task.service.impl.StudentServiceImpl;

@ExtendWith(MockitoExtension.class)
public class P3StudentRestControllerStudentServicePairTest {

    @Mock
    private Logger logger;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private GroupRepository groupRepository;

    private StudentController controller;

    @BeforeEach
    void setUp() {
        controller = new StudentController(logger, new StudentServiceImpl(logger, studentRepository, groupRepository));
    }

    @Test
    @DisplayName("C07 GET /students returns all students as DTOs")
    void c07GetStudentsReturnsAll() {
        Group group = group(1, "KB-21", 2021);
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student(1, "Ann", "Lee", group), student(2, "Bob", "Kim", null)));

        List<StudentDto> result = controller.getStudents();

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertEquals(1, result.get(0).getGroupId()),
                () -> assertEquals(0, result.get(1).getGroupId()));
    }

    @Test
    @DisplayName("C07 GET /students with no data returns an empty list")
    void c07GetStudentsEmpty() {
        when(studentRepository.findAll()).thenReturn(Collections.emptyList());

        assertTrue(controller.getStudents().isEmpty());
        verify(studentRepository, atLeastOnce()).findAll();
    }

    @Test
    @DisplayName("C08 GET /students/{id} returns the converted student")
    void c08GetStudentById() {
        when(studentRepository.getOne(4)).thenReturn(student(4, "Ann", "Lee", group(1, "KB-21", 2021)));

        StudentDto result = controller.getStudentById(4);

        assertAll(
                () -> assertEquals(4, result.getId()),
                () -> assertEquals(1004, result.getIdFees()),
                () -> assertEquals("KB-21", result.getGroupTitle()));
    }

    @Test
    @DisplayName("C08 GET /students/{id} propagates EntityNotFoundException")
    void c08GetStudentByIdNotFound() {
        when(studentRepository.getOne(404)).thenThrow(new EntityNotFoundException("missing"));

        assertThrows(EntityNotFoundException.class, () -> controller.getStudentById(404));
    }

    @Test
    @DisplayName("C09 POST /students with id=0 routes to create() and saves once")
    void c09SaveStudentCreates() {
        when(studentRepository.saveAndFlush(any(Student.class))).thenReturn(student(11, "Ann", "Lee", null));

        StudentDto result = controller.saveStudent(studentDto(0, "Ann", "Lee", 0));

        assertEquals(11, result.getId());
        verify(studentRepository, times(1)).saveAndFlush(any(Student.class));
        verify(studentRepository, never()).existsById(any());
    }

    @Test
    @DisplayName("C09 POST /students with unknown id routes to update() and throws not found")
    void c09SaveStudentUpdateNotFound() {
        when(studentRepository.existsById(77)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> controller.saveStudent(studentDto(77, "Ann", "Lee", 0)));
        verify(studentRepository, never()).saveAndFlush(any(Student.class));
    }

    @Test
    @DisplayName("C10 POST /students with existing id updates the entity loaded via getOne")
    void c10SaveStudentUpdates() {
        Group group = group(2, "KB-22", 2022);
        when(studentRepository.existsById(8)).thenReturn(true);
        when(studentRepository.getOne(8)).thenReturn(student(8, "Old", "Lee", null));
        when(groupRepository.getOne(2)).thenReturn(group);
        when(studentRepository.saveAndFlush(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentDto result = controller.saveStudent(studentDto(8, "New", "Lee", 2));

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).saveAndFlush(captor.capture());
        assertAll(
                () -> assertEquals(8, captor.getValue().getId()),
                () -> assertEquals("New", captor.getValue().getFirstName()),
                () -> assertEquals("KB-22", result.getGroupTitle()));
    }

    @Test
    @DisplayName("C10 POST /students update wraps DataIntegrityViolationException in EntityNotValidException")
    void c10SaveStudentUpdateInvalid() {
        when(studentRepository.existsById(8)).thenReturn(true);
        when(studentRepository.getOne(8)).thenReturn(student(8, "Old", "Lee", null));
        when(studentRepository.saveAndFlush(any(Student.class))).thenThrow(new DataIntegrityViolationException("fees not unique"));

        assertThrows(EntityNotValidException.class, () -> controller.saveStudent(studentDto(8, "New", "Lee", 0)));
    }
}
