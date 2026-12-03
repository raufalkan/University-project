package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.group;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.studentDto;

import java.util.Arrays;
import java.util.List;

import javax.persistence.EntityNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;

import ua.com.foxminded.task.controller.StudentController;
import ua.com.foxminded.task.dao.GroupRepository;
import ua.com.foxminded.task.domain.dto.GroupDto;
import ua.com.foxminded.task.domain.dto.StudentDto;
import ua.com.foxminded.task.service.StudentService;
import ua.com.foxminded.task.service.impl.GroupServiceImpl;

@ExtendWith(MockitoExtension.class)
public class P2StudentControllerGroupServicePairTest {

    @Mock
    private Logger logger;
    @Mock
    private StudentService studentService;
    @Mock
    private GroupRepository groupRepository;
    @Mock
    private BindingResult bindingResult;

    private StudentController controller;
    private ExtendedModelMap model;

    @BeforeEach
    void setUp() {
        GroupServiceImpl groupService = new GroupServiceImpl(logger, groupRepository);
        controller = new StudentController(logger, studentService, groupService);
        model = new ExtendedModelMap();
    }

    @Test
    @DisplayName("C05 editGet() without id loads the group list from the real GroupService")
    void c05EditGetNewStudentLoadsGroups() {
        when(groupRepository.findAll()).thenReturn(Arrays.asList(group(1, "KB-21", 2021), group(2, "KB-22", 2022)));

        String view = controller.editGet(null, model);

        @SuppressWarnings("unchecked")
        List<GroupDto> groups = (List<GroupDto>) model.getAttribute("groups");
        assertAll(
                () -> assertEquals("student/student_edit", view),
                () -> assertEquals(2, groups.size()),
                () -> assertEquals("KB-22", groups.get(1).getTitle()),
                () -> assertEquals(0, ((StudentDto) model.getAttribute("studentDto")).getId()));
        verify(studentService, never()).findByIdDto(anyInt());
    }

    @Test
    @DisplayName("C05 editGet() still loads groups when the student lookup fails")
    void c05EditGetStudentNotFoundStillLoadsGroups() {
        when(studentService.findByIdDto(9)).thenThrow(new EntityNotFoundException());
        when(groupRepository.findAll()).thenReturn(Arrays.asList(group(1, "KB-21", 2021)));

        controller.editGet("9", model);

        assertAll(
                () -> assertEquals("Problem with finding group", model.getAttribute("errorMessage")),
                () -> assertEquals(1, ((List<?>) model.getAttribute("groups")).size()));
        verify(groupRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("C06 editPost() with binding errors reloads groups and never calls StudentService")
    void c06EditPostBindingErrorsReloadGroups() {
        when(bindingResult.hasErrors()).thenReturn(true);
        when(groupRepository.findAll()).thenReturn(Arrays.asList(group(1, "KB-21", 2021)));

        String view = controller.editPost(studentDto(0, "", "", 1), bindingResult, model);

        assertAll(
                () -> assertEquals("student/student_edit", view),
                () -> assertEquals("You enter incorrect data!", model.getAttribute("errorMessage")),
                () -> assertEquals(1, ((List<?>) model.getAttribute("groups")).size()));
        verify(studentService, never()).create(any(StudentDto.class));
        verify(studentService, never()).update(any(StudentDto.class));
    }

    @Test
    @DisplayName("C06 editPost() with valid data does not touch GroupService")
    void c06EditPostValidDataSkipsGroups() {
        StudentDto input = studentDto(0, "Ann", "Lee", 1);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(studentService.create(input)).thenReturn(studentDto(3, "Ann", "Lee", 1));

        controller.editPost(input, bindingResult, model);

        assertNull(model.getAttribute("groups"));
        verify(groupRepository, never()).findAll();
    }
}
