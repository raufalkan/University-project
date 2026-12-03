package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.group;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import ua.com.foxminded.task.dao.GroupRepository;
import ua.com.foxminded.task.service.impl.GroupServiceImpl;
import ua.com.foxminded.task.validation.validator.property.unique.impl.GroupCommand;

@ExtendWith(MockitoExtension.class)
public class P6GroupCommandGroupServicePairTest {

    @Mock
    private Logger logger;
    @Mock
    private GroupRepository groupRepository;

    private GroupCommand command;

    @BeforeEach
    void setUp() {
        command = new GroupCommand(new GroupServiceImpl(logger, groupRepository));
    }

    @Test
    @DisplayName("C16 check() is true when the service finds no group with that title")
    void c16UnknownTitlePasses() {
        when(groupRepository.findByTitle("KB-99")).thenReturn(null);

        assertTrue(command.check("0", "KB-99"));
        verify(groupRepository, times(1)).findByTitle("KB-99");
    }

    @Test
    @DisplayName("C16 check() is true when the found group has the same id")
    void c16SameIdPasses() {
        when(groupRepository.findByTitle("KB-21")).thenReturn(group(4, "KB-21", 2021));

        assertTrue(command.check("4", "KB-21"));
    }

    @Test
    @DisplayName("C17 check() is false when the title belongs to a different group")
    void c17OtherIdFails() {
        when(groupRepository.findByTitle("KB-21")).thenReturn(group(4, "KB-21", 2021));

        assertFalse(command.check("5", "KB-21"));
    }

    @Test
    @DisplayName("C17 check() throws NumberFormatException for a non-numeric id when the title exists")
    void c17NonNumericIdThrows() {
        when(groupRepository.findByTitle("KB-21")).thenReturn(group(4, "KB-21", 2021));

        assertThrows(NumberFormatException.class, () -> command.check("abc", "KB-21"));
    }
}
