package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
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
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;

import ua.com.foxminded.task.controller.StudentController;
import ua.com.foxminded.task.dao.GroupRepository;
import ua.com.foxminded.task.dao.StudentRepository;
import ua.com.foxminded.task.domain.Group;
import ua.com.foxminded.task.domain.Student;
import ua.com.foxminded.task.domain.dto.StudentDto;
import ua.com.foxminded.task.service.GroupService;
import ua.com.foxminded.task.service.impl.StudentServiceImpl;

@ExtendWith(MockitoExtension.class)
public class P1StudentControllerStudentServicePairTest {

    @Mock
    private Logger logger;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private GroupRepository groupRepository;
    @Mock
    private GroupService groupService;
    @Mock
    private BindingResult bindingResult;

    private StudentController controller;
    private ExtendedModelMap model;

    @BeforeEach
    void setUp() {
        StudentServiceImpl studentService = new StudentServiceImpl(logger, studentRepository, groupRepository);
        controller = new StudentController(logger, studentService, groupService);
        model = new ExtendedModelMap();
    }

    @Test
    @DisplayName("C01 students() puts every student converted by the real service into the model")
    void c01StudentsListsAllStudents() {
        Group group = group(1, "KB-21", 2021);
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student(1, "Ann", "Lee", group), student(2, "Bob", "Kim", group)));

        String view = controller.students(model);

        @SuppressWarnings("unchecked")
        List<StudentDto> students = (List<StudentDto>) model.getAttribute("students");
        assertAll(
                () -> assertEquals("student/students", view),
                () -> assertEquals(2, students.size()),
                () -> assertEquals("KB-21", students.get(0).getGroupTitle()));
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("C01 students() with an empty repository gives an empty list and no error")
    void c01StudentsEmptyRepository() {
        when(studentRepository.findAll()).thenReturn(Collections.emptyList());

        controller.students(model);

        assertAll(
                () -> assertTrue(((List<?>) model.getAttribute("students")).isEmpty()),
                () -> assertNull(model.getAttribute("errorMessage")));
    }

    @Test
    @DisplayName("C02 student(id) shows the student returned by the service")
    void c02StudentFound() {
        when(studentRepository.getOne(7)).thenReturn(student(7, "Ann", "Lee", group(1, "KB-21", 2021)));

        String view = controller.student("7", model);

        StudentDto dto = (StudentDto) model.getAttribute("studentDto");
        assertAll(
                () -> assertEquals("student/student", view),
                () -> assertEquals(7, dto.getId()),
                () -> assertEquals("Ann", dto.getFirstName()),
                () -> assertNull(model.getAttribute("errorMessage")));
    }

    @Test
    @DisplayName("C02 student(id) maps EntityNotFoundException from the service to an error message")
    void c02StudentNotFound() {
        when(studentRepository.getOne(99)).thenThrow(new EntityNotFoundException("no student"));

        controller.student("99", model);

        assertAll(
                () -> assertNull(model.getAttribute("studentDto")),
                () -> assertEquals("Student by id#99 not found!", model.getAttribute("errorMessage")));
    }

    @Test
    @DisplayName("C02 student(id) with a non-numeric id never reaches the repository")
    void c02StudentNonNumericId() {
        controller.student("abc", model);

        assertEquals("Student id# must be numeric!", model.getAttribute("errorMessage"));
        verify(studentRepository, never()).getOne(anyInt());
    }

    @Test
    @DisplayName("C03 editPost() with id=0 creates the student through the service")
    void c03EditPostCreatesStudent() {
        Group group = group(1, "KB-21", 2021);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(groupRepository.getOne(1)).thenReturn(group);
        when(studentRepository.saveAndFlush(any(Student.class))).thenReturn(student(10, "Ann", "Lee", group));

        String view = controller.editPost(studentDto(0, "Ann", "Lee", 1), bindingResult, model);

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).saveAndFlush(captor.capture());
        assertAll(
                () -> assertEquals("student/student", view),
                () -> assertEquals("Record student was created", model.getAttribute("successMessage")),
                () -> assertEquals(10, ((StudentDto) model.getAttribute("studentDto")).getId()),
                () -> assertEquals("Ann", captor.getValue().getFirstName()),
                () -> assertEquals(group, captor.getValue().getGroup()));
    }

    @Test
    @DisplayName("C03 editPost() turns a DataIntegrityViolationException into a 'not valid' message")
    void c03EditPostCreateInvalidData() {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(groupRepository.getOne(1)).thenReturn(group(1, "KB-21", 2021));
        when(studentRepository.saveAndFlush(any(Student.class))).thenThrow(new DataIntegrityViolationException("dup"));

        String view = controller.editPost(studentDto(0, "Ann", "Lee", 1), bindingResult, model);

        assertAll(
                () -> assertEquals("student/student_edit", view),
                () -> assertEquals("Record sudent was not updated/created! The data is not valid!", model.getAttribute("errorMessage")));
    }

    @Test
    @DisplayName("C04 editPost() with an existing id updates the student")
    void c04EditPostUpdatesStudent() {
        Group group = group(1, "KB-21", 2021);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(studentRepository.existsById(5)).thenReturn(true);
        when(studentRepository.getOne(5)).thenReturn(student(5, "Old", "Name", group));
        when(groupRepository.getOne(1)).thenReturn(group);
        when(studentRepository.saveAndFlush(any(Student.class))).thenReturn(student(5, "New", "Name", group));

        controller.editPost(studentDto(5, "New", "Name", 1), bindingResult, model);

        assertAll(
                () -> assertEquals("Record student was updated!", model.getAttribute("successMessage")),
                () -> assertEquals("New", ((StudentDto) model.getAttribute("studentDto")).getFirstName()));
        verify(studentRepository, times(1)).existsById(5);
    }

    @Test
    @DisplayName("C04 editPost() for a missing student shows 'not found' and never saves")
    void c04EditPostUpdateNotFound() {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(studentRepository.existsById(42)).thenReturn(false);

        String view = controller.editPost(studentDto(42, "Ann", "Lee", 1), bindingResult, model);

        assertAll(
                () -> assertEquals("student/student_edit", view),
                () -> assertTrue(((String) model.getAttribute("errorMessage")).endsWith("not found!")));
        verify(studentRepository, never()).saveAndFlush(any(Student.class));
    }
}
