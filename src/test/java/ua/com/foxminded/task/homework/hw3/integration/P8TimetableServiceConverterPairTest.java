package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.DATE;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.group;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.subject;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.timetableItem;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.timetableItemDto;

import java.time.LocalDate;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.dao.DataIntegrityViolationException;

import ua.com.foxminded.task.dao.AuditoryRepository;
import ua.com.foxminded.task.dao.GroupRepository;
import ua.com.foxminded.task.dao.LectureRepository;
import ua.com.foxminded.task.dao.SubjectRepository;
import ua.com.foxminded.task.dao.TeacherRepository;
import ua.com.foxminded.task.dao.TimetableItemRepository;
import ua.com.foxminded.task.dao.exception.EntityAlreadyExistsException;
import ua.com.foxminded.task.dao.exception.EntityNotValidException;
import ua.com.foxminded.task.dao.filter.TimetableItemSpecification;
import ua.com.foxminded.task.domain.TimetableFilters;
import ua.com.foxminded.task.domain.TimetableItem;
import ua.com.foxminded.task.domain.dto.TimetableItemDto;
import ua.com.foxminded.task.service.impl.TimetableItemServiceImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class P8TimetableServiceConverterPairTest {

    private static final LocalDate INVALID_DATE = DATE.plusDays(1);

    @Mock
    private Logger logger;
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private SubjectRepository subjectRepository;
    @Mock
    private AuditoryRepository auditoryRepository;
    @Mock
    private LectureRepository lectureRepository;
    @Mock
    private GroupRepository groupRepository;
    @Mock
    private TimetableItemRepository timetableItemRepository;

    private TimetableItemServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TimetableItemServiceImpl(teacherRepository, subjectRepository, auditoryRepository,
                lectureRepository, groupRepository, timetableItemRepository, logger);
        TimetableItem bare = new TimetableItem();
        bare.setId(2);

        when(timetableItemRepository.getOne(1)).thenReturn(timetableItem(1));
        when(timetableItemRepository.getOne(2)).thenReturn(bare);
        when(timetableItemRepository.getOne(9)).thenReturn(timetableItem(9));
        when(timetableItemRepository.findAll()).thenReturn(Arrays.asList(timetableItem(1), timetableItem(2)));
        when(timetableItemRepository.findAll(any(TimetableItemSpecification.class))).thenReturn(Collections.singletonList(timetableItem(3)));
        when(timetableItemRepository.existsById(9)).thenReturn(true);
        when(timetableItemRepository.existsById(404)).thenReturn(false);
        when(subjectRepository.getOne(2)).thenReturn(subject(2, "Math"));
        when(groupRepository.getOne(6)).thenReturn(group(6, "KB-21", 2021));
        when(timetableItemRepository.saveAndFlush(argThat((TimetableItem t) -> t != null && t.getId() == 0 && DATE.equals(t.getDate()))))
                .thenReturn(timetableItem(20));
        when(timetableItemRepository.saveAndFlush(argThat((TimetableItem t) -> t != null && INVALID_DATE.equals(t.getDate()))))
                .thenThrow(new DataIntegrityViolationException("fk"));
        when(timetableItemRepository.saveAndFlush(argThat((TimetableItem t) -> t != null && t.getId() == 9)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("C20 findByIdDto() converts every relation of a full timetable item")
    void c20FindByIdDtoFullItem() {
        TimetableItemDto dto = service.findByIdDto(1);

        assertAll(
                () -> assertEquals(1, dto.getId()),
                () -> assertEquals("Math", dto.getSubjectTitle()),
                () -> assertEquals("A-101", dto.getAuditoryTitle()),
                () -> assertEquals("1", dto.getLectureTitle()),
                () -> assertEquals("Ivan", dto.getTeacherTitle()),
                () -> assertEquals(1, dto.getGroups().size()),
                () -> assertEquals(DATE, dto.getDate()));
    }

    @Test
    @DisplayName("C20 findByIdDto() leaves titles null and ids 0 when relations are missing")
    void c20FindByIdDtoEmptyRelations() {
        TimetableItemDto dto = service.findByIdDto(2);

        assertAll(
                () -> assertNull(dto.getSubjectTitle()),
                () -> assertNull(dto.getTeacherTitle()),
                () -> assertEquals(0, dto.getAuditoryId()),
                () -> assertTrue(dto.getGroups().isEmpty()));
    }

    @Test
    @DisplayName("C21 findAllDto() converts every item returned by the repository")
    void c21FindAllDto() {
        List<TimetableItemDto> result = service.findAllDto();

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertEquals(2, result.get(1).getId()));
    }

    @Test
    @DisplayName("C21 findAllByFilters() passes a specification and converts the filtered result")
    void c21FindAllByFilters() {
        TimetableFilters filters = new TimetableFilters();
        filters.setSelectedTeacher(5);

        List<TimetableItemDto> result = service.findAllByFilters(filters);

        assertEquals(5, result.get(0).getTeacherId());
        verify(timetableItemRepository, times(1)).findAll(any(TimetableItemSpecification.class));
    }

    @Test
    @DisplayName("C22 create() saves a new item and returns the converted saved entity")
    void c22CreateSavesAndConverts() {
        TimetableItemDto result = service.create(timetableItemDto(0));

        ArgumentCaptor<TimetableItem> captor = ArgumentCaptor.forClass(TimetableItem.class);
        verify(timetableItemRepository).saveAndFlush(captor.capture());
        assertAll(
                () -> assertEquals(20, result.getId()),
                () -> assertEquals("Math", captor.getValue().getSubject().getTitle()),
                () -> assertEquals("KB-21", captor.getValue().getGroups().get(0).getTitle()));
    }

    @Test
    @DisplayName("C22 create() wraps DataIntegrityViolationException; create() with id!=0 never saves")
    void c22CreateErrors() {
        TimetableItemDto invalid = timetableItemDto(0);
        invalid.setDate(INVALID_DATE);

        assertThrows(EntityNotValidException.class, () -> service.create(invalid));
        assertThrows(EntityAlreadyExistsException.class, () -> service.create(timetableItemDto(5)));
        verify(timetableItemRepository, times(1)).saveAndFlush(any(TimetableItem.class));
    }

    @Test
    @DisplayName("C23 update() of an existing item reloads it with getOne and saves it")
    void c23UpdateExisting() {
        TimetableItemDto result = service.update(timetableItemDto(9));

        assertEquals(9, result.getId());
        verify(timetableItemRepository).getOne(9);
    }

    @Test
    @DisplayName("C23 update() of a missing item throws EntityNotFoundException and never saves")
    void c23UpdateMissing() {
        assertThrows(EntityNotFoundException.class, () -> service.update(timetableItemDto(404)));
        verify(timetableItemRepository, never()).saveAndFlush(any(TimetableItem.class));
    }
}
