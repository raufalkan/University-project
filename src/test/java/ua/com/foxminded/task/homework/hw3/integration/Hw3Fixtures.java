package ua.com.foxminded.task.homework.hw3.integration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ua.com.foxminded.task.domain.Auditory;
import ua.com.foxminded.task.domain.Group;
import ua.com.foxminded.task.domain.Lecture;
import ua.com.foxminded.task.domain.Student;
import ua.com.foxminded.task.domain.Subject;
import ua.com.foxminded.task.domain.Teacher;
import ua.com.foxminded.task.domain.TimetableItem;
import ua.com.foxminded.task.domain.dto.GroupDto;
import ua.com.foxminded.task.domain.dto.StudentDto;
import ua.com.foxminded.task.domain.dto.TimetableItemDto;

final class Hw3Fixtures {

    static final LocalDate DATE = LocalDate.of(2026, 11, 30);

    private Hw3Fixtures() {
    }

    static Group group(int id, String title, int yearEntry) {
        Group group = new Group();
        group.setId(id);
        group.setTitle(title);
        group.setYearEntry(yearEntry);
        return group;
    }

    static GroupDto groupDto(int id, String title, int yearEntry) {
        GroupDto groupDto = new GroupDto();
        groupDto.setId(id);
        groupDto.setTitle(title);
        groupDto.setYearEntry(yearEntry);
        return groupDto;
    }

    static Student student(int id, String firstName, String lastName, Group group) {
        Student student = new Student();
        student.setId(id);
        student.setFirstName(firstName);
        student.setMiddleName("M");
        student.setLastName(lastName);
        student.setBirthday(LocalDate.of(2000, 1, 1));
        student.setIdFees(1000 + id);
        student.setGroup(group);
        return student;
    }

    static StudentDto studentDto(int id, String firstName, String lastName, int groupId) {
        StudentDto studentDto = new StudentDto();
        studentDto.setId(id);
        studentDto.setFirstName(firstName);
        studentDto.setMiddleName("M");
        studentDto.setLastName(lastName);
        studentDto.setBirthday(LocalDate.of(2000, 1, 1));
        studentDto.setIdFees(1000 + id);
        studentDto.setGroupId(groupId);
        return studentDto;
    }

    static Subject subject(int id, String title) {
        Subject subject = new Subject();
        subject.setId(id);
        subject.setTitle(title);
        return subject;
    }

    static Auditory auditory(int id, String number) {
        Auditory auditory = new Auditory();
        auditory.setId(id);
        auditory.setAuditoryNumber(number);
        return auditory;
    }

    static Lecture lecture(int id, String number) {
        Lecture lecture = new Lecture();
        lecture.setId(id);
        lecture.setNumber(number);
        return lecture;
    }

    static Teacher teacher(int id, String firstName) {
        Teacher teacher = new Teacher();
        teacher.setId(id);
        teacher.setFirstName(firstName);
        return teacher;
    }

    static TimetableItem timetableItem(int id) {
        TimetableItem item = new TimetableItem();
        item.setId(id);
        item.setSubject(subject(2, "Math"));
        item.setAuditory(auditory(3, "A-101"));
        item.setLecture(lecture(4, "1"));
        item.setTeacher(teacher(5, "Ivan"));
        List<Group> groups = new ArrayList<>();
        groups.add(group(6, "KB-21", 2021));
        item.setGroups(groups);
        item.setDate(DATE);
        return item;
    }

    static TimetableItemDto timetableItemDto(int id) {
        TimetableItemDto dto = new TimetableItemDto();
        dto.setId(id);
        dto.setSubjectId(2);
        dto.setAuditoryId(3);
        dto.setLectureId(4);
        dto.setTeacherId(5);
        List<GroupDto> groups = new ArrayList<>();
        groups.add(groupDto(6, "KB-21", 2021));
        dto.setGroups(groups);
        dto.setDate(DATE);
        return dto;
    }
}
