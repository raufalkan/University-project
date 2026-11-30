# HW3 – Proof of Counts

Every number below is the raw output of the command shown.

| Requirement | Required | Actual |
|---|---|---|
| Classes that call each other (real, under test) | ≥ 4 | 9 constructors (+ static ConverterToDtoService) |
| Integration test cases | ≥ 20 | 25 |
| @Test methods | ≥ 40 | 51 |
| Distinct when().thenReturn() behaviors on `studentRepository` | ≥ 5 | 6 (method + argument kind) |
| Distinct when().thenReturn() behaviors on `groupRepository` | ≥ 5 | 5 (method + argument kind) |
| Distinct when().thenReturn() behaviors on `timetableItemRepository` | ≥ 5 | 6 (method + argument kind) |
| verify() calls | ≥ 10 | 39 |
| Tests passing | all | see `test_output.txt` |

## 1. Classes used

Real objects created in the tests (both sides of each pair):

```console
$ grep -hoE 'new (StudentController|GroupController|StudentServiceImpl|GroupServiceImpl|TimetableItemServiceImpl|MaxStudentsInGroupLimitValidator|PropertyUniqueValidator|AuditoryAndTimeUniqueValidator|GroupCommand)\(' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | sort | uniq -c
   1 new AuditoryAndTimeUniqueValidator(
   2 new GroupCommand(
   1 new GroupController(
   3 new GroupServiceImpl(
   1 new MaxStudentsInGroupLimitValidator(
   1 new PropertyUniqueValidator(
   3 new StudentController(
   3 new StudentServiceImpl(
   2 new TimetableItemServiceImpl(
```

Imports show which StudentController is meant (MVC vs REST):

```console
$ grep -hE '^import ua.com.foxminded.task.(controller|service.impl|validation.validator)\.' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | sort -u
import ua.com.foxminded.task.controller.StudentController;
import ua.com.foxminded.task.controller.rest.GroupController;
import ua.com.foxminded.task.controller.rest.StudentController;
import ua.com.foxminded.task.service.impl.GroupServiceImpl;
import ua.com.foxminded.task.service.impl.StudentServiceImpl;
import ua.com.foxminded.task.service.impl.TimetableItemServiceImpl;
import ua.com.foxminded.task.validation.validator.AuditoryAndTimeUniqueValidator;
import ua.com.foxminded.task.validation.validator.MaxStudentsInGroupLimitValidator;
import ua.com.foxminded.task.validation.validator.PropertyUniqueValidator;
import ua.com.foxminded.task.validation.validator.property.unique.Command;
import ua.com.foxminded.task.validation.validator.property.unique.impl.GroupCommand;
```

## 2. Integration test cases

```console
$ grep -ho 'DisplayName("C[0-9]*' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | sed 's/DisplayName("//' | sort -u | tr '\n' ' '; echo
C01 C02 C03 C04 C05 C06 C07 C08 C09 C10 C11 C12 C13 C14 C15 C16 C17 C18 C19 C20 C21 C22 C23 C24 C25 
```

```console
$ grep -ho 'DisplayName("C[0-9]*' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | sort -u | wc -l
      25
```

## 3. @Test methods

```console
$ grep -c '@Test' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*PairTest.java
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P1StudentControllerStudentServicePairTest.java:9
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P2StudentControllerGroupServicePairTest.java:4
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P3StudentRestControllerStudentServicePairTest.java:8
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P4MaxStudentsValidatorStudentServicePairTest.java:6
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P5PropertyUniqueValidatorGroupCommandPairTest.java:4
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P6GroupCommandGroupServicePairTest.java:4
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P7AuditoryTimeValidatorTimetableServicePairTest.java:4
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P8TimetableServiceConverterPairTest.java:8
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P9GroupRestControllerGroupServicePairTest.java:4
```

```console
$ grep -h '@Test' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | wc -l
      51
```

## 4. when().thenReturn() per mock

### `studentRepository`

```console
$ grep -hoE "when\(studentRepository\.[a-zA-Z]+\([^;]*\.thenReturn" src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | grep -oE "studentRepository\.[a-zA-Z]+\([a-zA-Z]*" | sort | uniq -c
   6 studentRepository.countByGroupId(
   5 studentRepository.existsById(
   4 studentRepository.existsStudentByIdAndGroupId(
   4 studentRepository.findAll(
   5 studentRepository.getOne(
   3 studentRepository.saveAndFlush(any
```

```console
$ grep -hoE "when\(studentRepository\.[a-zA-Z]+\([^;]*\.thenReturn" src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | wc -l
      27
```

### `groupRepository`

```console
$ grep -hoE "when\(groupRepository\.[a-zA-Z]+\([^;]*\.thenReturn" src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | grep -oE "groupRepository\.[a-zA-Z]+\([a-zA-Z]*" | sort | uniq -c
   2 groupRepository.existsById(
   4 groupRepository.findAll(
   4 groupRepository.findByTitle(
   8 groupRepository.getOne(
   1 groupRepository.saveAndFlush(any
```

```console
$ grep -hoE "when\(groupRepository\.[a-zA-Z]+\([^;]*\.thenReturn" src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | wc -l
      19
```

### `timetableItemRepository`

```console
$ grep -hoE "when\(timetableItemRepository\.[a-zA-Z]+\([^;]*\.thenReturn" src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | grep -oE "timetableItemRepository\.[a-zA-Z]+\([a-zA-Z]*" | sort | uniq -c
   2 timetableItemRepository.existsById(
   1 timetableItemRepository.findAll(
   1 timetableItemRepository.findAll(any
   3 timetableItemRepository.findByAuditoryIdAndLectureIdAndDate(
   3 timetableItemRepository.getOne(
   1 timetableItemRepository.saveAndFlush(any
```

```console
$ grep -hoE "when\(timetableItemRepository\.[a-zA-Z]+\([^;]*\.thenReturn" src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | wc -l
      11
```

Exceptions stubbed with thenThrow (negative paths):

```console
$ grep -hoE 'when\([a-zA-Z]+\.[a-zA-Z]+\([^;]*\.thenThrow\(new [A-Za-z]+' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | sed -E 's/\(.*thenThrow\(new / -> /; s/^when\(//' | sort | uniq -c
   4 when -> DataIntegrityViolationException
   4 when -> EntityNotFoundException
```

## 5. verify() calls

```console
$ grep -c 'verify(' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*PairTest.java
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P1StudentControllerStudentServicePairTest.java:5
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P2StudentControllerGroupServicePairTest.java:5
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P3StudentRestControllerStudentServicePairTest.java:5
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P4MaxStudentsValidatorStudentServicePairTest.java:6
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P5PropertyUniqueValidatorGroupCommandPairTest.java:5
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P6GroupCommandGroupServicePairTest.java:1
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P7AuditoryTimeValidatorTimetableServicePairTest.java:5
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P8TimetableServiceConverterPairTest.java:5
src/test/java/ua/com/foxminded/task/homework/hw3/integration/P9GroupRestControllerGroupServicePairTest.java:2
```

```console
$ grep -ho 'verify(' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | wc -l
      39
```

Verification modes used:

```console
$ grep -hoE 'times\([0-9]\)|never\(\)|atLeastOnce\(\)|ArgumentCaptor\.forClass' src/test/java/ua/com/foxminded/task/homework/hw3/integration/*.java | sed 's/([0-9])/(n)/' | sort | uniq -c
   5 ArgumentCaptor.forClass
   1 atLeastOnce()
  16 never()
  10 times(n)
```

## 6. Test result

```console
$ grep -E 'Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$|BUILD' docs/hw3/test_output.txt | sort -u
[INFO] BUILD SUCCESS
[INFO] Tests run: 51, Failures: 0, Errors: 0, Skipped: 0
[WARNING] Tests run: 453, Failures: 0, Errors: 0, Skipped: 1
```

