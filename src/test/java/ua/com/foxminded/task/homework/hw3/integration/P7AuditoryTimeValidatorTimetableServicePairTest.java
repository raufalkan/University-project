package ua.com.foxminded.task.homework.hw3.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.DATE;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.timetableItem;
import static ua.com.foxminded.task.homework.hw3.integration.Hw3Fixtures.timetableItemDto;

import java.time.LocalDate;

import javax.validation.ConstraintValidatorContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.test.util.ReflectionTestUtils;

import ua.com.foxminded.task.dao.AuditoryRepository;
import ua.com.foxminded.task.dao.GroupRepository;
import ua.com.foxminded.task.dao.LectureRepository;
import ua.com.foxminded.task.dao.SubjectRepository;
import ua.com.foxminded.task.dao.TeacherRepository;
import ua.com.foxminded.task.dao.TimetableItemRepository;
import ua.com.foxminded.task.domain.dto.TimetableItemDto;
import ua.com.foxminded.task.service.impl.TimetableItemServiceImpl;
import ua.com.foxminded.task.validation.validator.AuditoryAndTimeUniqueValidator;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class P7AuditoryTimeValidatorTimetableServicePairTest {

    private static final int FREE_LECTURE = 5;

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
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private ConstraintValidatorContext context;

    private AuditoryAndTimeUniqueValidator validator;

    @BeforeEach
    void setUp() {
        TimetableItemServiceImpl service = new TimetableItemServiceImpl(teacherRepository, subjectRepository,
                auditoryRepository, lectureRepository, groupRepository, timetableItemRepository, logger);
        validator = new AuditoryAndTimeUniqueValidator();
        ReflectionTestUtils.setField(validator, "timetableItemService", service);
        ReflectionTestUtils.setField(validator, "logger", logger);
        ReflectionTestUtils.setField(validator, "message", "Auditory is busy");
        ReflectionTestUtils.setField(validator, "fieldError", "auditoryId");

        when(timetableItemRepository.findByAuditoryIdAndLectureIdAndDate(3, FREE_LECTURE, DATE)).thenReturn(null);
        when(timetableItemRepository.findByAuditoryIdAndLectureIdAndDate(3, 4, DATE)).thenReturn(timetableItem(12));
    }

    @Test
    @DisplayName("C18 a free auditory/lecture/date slot is valid; the service receives the parsed values")
    void c18FreeSlotIsValid() {
        TimetableItemDto dto = timetableItemDto(0);
        dto.setLectureId(FREE_LECTURE);

        assertTrue(validator.isValid(dto, context));

        ArgumentCaptor<LocalDate> dateCaptor = ArgumentCaptor.forClass(LocalDate.class);
        verify(timetableItemRepository).findByAuditoryIdAndLectureIdAndDate(eq(3), eq(FREE_LECTURE), dateCaptor.capture());
        assertEquals(DATE, dateCaptor.getValue());
    }

    @Test
    @DisplayName("C18 the slot occupied by the same item (editing itself) is valid")
    void c18SameItemIsValid() {
        assertTrue(validator.isValid(timetableItemDto(12), context));
        verify(context, never()).disableDefaultConstraintViolation();
    }

    @Test
    @DisplayName("C19 a slot taken by another item is rejected with a violation on 'auditoryId'")
    void c19BusySlotIsInvalid() {
        boolean result = validator.isValid(timetableItemDto(0), context);

        assertAll(
                () -> assertFalse(result),
                () -> verify(context).disableDefaultConstraintViolation(),
                () -> verify(context.buildConstraintViolationWithTemplate("Auditory is busy")).addPropertyNode("auditoryId"));
    }

    @Test
    @DisplayName("C19 a DTO without a date fails with NullPointerException before the service is called")
    void c19MissingDateThrows() {
        TimetableItemDto dto = timetableItemDto(0);
        dto.setDate(null);

        assertThrows(NullPointerException.class, () -> validator.isValid(dto, context));
        verify(timetableItemRepository, never()).findByAuditoryIdAndLectureIdAndDate(anyInt(), anyInt(), any());
    }
}
