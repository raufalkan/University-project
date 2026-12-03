package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.group;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.groupDto;

import java.util.Arrays;
import java.util.List;

import javax.persistence.EntityNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.dao.DataIntegrityViolationException;

import ua.com.foxminded.task.controller.rest.GroupController;
import ua.com.foxminded.task.dao.GroupRepository;
import ua.com.foxminded.task.dao.exception.EntityNotValidException;
import ua.com.foxminded.task.domain.Group;
import ua.com.foxminded.task.domain.dto.GroupDto;
import ua.com.foxminded.task.service.impl.GroupServiceImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class P9GroupRestControllerGroupServicePairTest {

    @Mock
    private Logger logger;
    @Mock
    private GroupRepository groupRepository;

    private GroupController controller;

    @BeforeEach
    void setUp() {
        controller = new GroupController(logger, new GroupServiceImpl(logger, groupRepository));

        when(groupRepository.findAll()).thenReturn(Arrays.asList(group(1, "KB-21", 2021), group(2, "KB-22", 2022)));
        when(groupRepository.getOne(2)).thenReturn(group(2, "KB-22", 2022));
        when(groupRepository.getOne(404)).thenThrow(new EntityNotFoundException());
        when(groupRepository.getOne(31)).thenReturn(group(31, "KB-31", 2025));
        when(groupRepository.existsById(31)).thenReturn(true);
        when(groupRepository.existsById(99)).thenReturn(false);
        when(groupRepository.saveAndFlush(argThat((Group g) -> g != null && "KB-30".equals(g.getTitle()))))
                .thenReturn(group(30, "KB-30", 2026));
        when(groupRepository.saveAndFlush(argThat((Group g) -> g != null && "KB-31b".equals(g.getTitle()))))
                .thenReturn(group(31, "KB-31b", 2026));
        when(groupRepository.saveAndFlush(argThat((Group g) -> g != null && "KB-21".equals(g.getTitle()))))
                .thenThrow(new DataIntegrityViolationException("title"));
    }

    @Test
    @DisplayName("C24 GET /groups and GET /groups/{id} return converted groups")
    void c24GetGroups() {
        List<GroupDto> all = controller.getGroups();
        GroupDto one = controller.getGroupById(2);

        assertAll(
                () -> assertEquals(2, all.size()),
                () -> assertEquals("KB-22", one.getTitle()),
                () -> assertEquals(Integer.valueOf(2022), one.getYearEntry()));
    }

    @Test
    @DisplayName("C24 GET /groups/{id} for a missing group propagates EntityNotFoundException")
    void c24GetGroupByIdNotFound() {
        assertThrows(EntityNotFoundException.class, () -> controller.getGroupById(404));
    }

    @Test
    @DisplayName("C25 POST /groups with id=0 creates; with an existing id updates")
    void c25SaveGroupCreateAndUpdate() {
        GroupDto created = controller.saveGroup(groupDto(0, "KB-30", 2026));
        GroupDto updated = controller.saveGroup(groupDto(31, "KB-31b", 2026));

        ArgumentCaptor<Group> captor = ArgumentCaptor.forClass(Group.class);
        verify(groupRepository, times(2)).saveAndFlush(captor.capture());
        assertAll(
                () -> assertEquals(30, created.getId()),
                () -> assertEquals("KB-31b", updated.getTitle()),
                () -> assertEquals("KB-31b", captor.getAllValues().get(1).getTitle()));
    }

    @Test
    @DisplayName("C25 POST /groups update of a missing group throws; a constraint violation is wrapped")
    void c25SaveGroupErrors() {
        assertThrows(EntityNotFoundException.class, () -> controller.saveGroup(groupDto(99, "X", 2026)));
        assertThrows(EntityNotValidException.class, () -> controller.saveGroup(groupDto(0, "KB-21", 2026)));
        verify(groupRepository, never()).getOne(99);
    }
}
