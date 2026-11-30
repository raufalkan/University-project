# HW3 – Pair-wise Integration Test Cases

All tests live in `src/test/java/ua/com/foxminded/task/homework/hw3/integration/`.
In every case **both classes of the pair are real objects** (created with `new`), every other dependency is a Mockito mock.
Repositories are Spring Data interfaces without an implementation, so they are always mocked.

## Classes under test (9 real classes)

| # | Class | Layer |
|---|---|---|
| 1 | `controller.StudentController` (MVC) | controller |
| 2 | `controller.rest.StudentController` (REST) | controller |
| 3 | `controller.rest.GroupController` (REST) | controller |
| 4 | `service.impl.StudentServiceImpl` | service |
| 5 | `service.impl.GroupServiceImpl` | service |
| 6 | `service.impl.TimetableItemServiceImpl` | service |
| 7 | `validation.validator.MaxStudentsInGroupLimitValidator` | validator |
| 8 | `validation.validator.PropertyUniqueValidator` + `AuditoryAndTimeUniqueValidator` | validator |
| 9 | `validation.validator.property.unique.impl.GroupCommand` | validator command |

`service.converter.ConverterToDtoService` (static utility) is always real.

## Pairs

| Pair | A → B (both real) | Test class |
|---|---|---|
| P1 | StudentController (MVC) → StudentServiceImpl | `P1StudentControllerStudentServicePairTest` |
| P2 | StudentController (MVC) → GroupServiceImpl | `P2StudentControllerGroupServicePairTest` |
| P3 | StudentController (REST) → StudentServiceImpl | `P3StudentRestControllerStudentServicePairTest` |
| P4 | MaxStudentsInGroupLimitValidator → StudentServiceImpl | `P4MaxStudentsValidatorStudentServicePairTest` |
| P5 | PropertyUniqueValidator → GroupCommand | `P5PropertyUniqueValidatorGroupCommandPairTest` |
| P6 | GroupCommand → GroupServiceImpl | `P6GroupCommandGroupServicePairTest` |
| P7 | AuditoryAndTimeUniqueValidator → TimetableItemServiceImpl | `P7AuditoryTimeValidatorTimetableServicePairTest` |
| P8 | TimetableItemServiceImpl → ConverterToDtoService | `P8TimetableServiceConverterPairTest` |
| P9 | GroupController (REST) → GroupServiceImpl | `P9GroupRestControllerGroupServicePairTest` |

Together the pairs form the chains
`StudentController → StudentServiceImpl ← MaxStudentsInGroupLimitValidator`,
`StudentController / GroupController → GroupServiceImpl ← GroupCommand ← PropertyUniqueValidator` and
`AuditoryAndTimeUniqueValidator → TimetableItemServiceImpl → ConverterToDtoService`
(see `callgraph.png`).

## The three main mocks

| Mock | Distinct `when(...).thenReturn(...)` behaviors |
|---|---|
| `StudentRepository` | `getOne`, `findAll`, `saveAndFlush`, `existsById`, `countByGroupId`, `existsStudentByIdAndGroupId` (6) |
| `GroupRepository` | `getOne`, `findAll`, `saveAndFlush`, `existsById`, `findByTitle` (5) |
| `TimetableItemRepository` | `getOne`, `findAll()`, `findAll(Specification)`, `saveAndFlush`, `existsById`, `findByAuditoryIdAndLectureIdAndDate` (6) |

Helper mocks (not counted): `Logger`, `BindingResult`, `ConstraintValidatorContext` (deep stubs), `StudentService`, `GroupService`, Subject/Auditory/Lecture/Teacher repositories.

## Case table (25 cases → 51 tests)

| Case ID | Pair (A-B) | Description | Mocked dependencies | Stubbed behaviors (when/then) | verify() used | Test method names |
|---|---|---|---|---|---|---|
| C01 | P1 StudentController(MVC)–StudentServiceImpl | List students page shows DTOs converted by the real service; empty repository | StudentRepository, GroupRepository, GroupService, Logger, BindingResult | `studentRepository.findAll()` → 2 students / `emptyList()` | `verify(studentRepository, times(1)).findAll()` | `c01StudentsListsAllStudents`, `c01StudentsEmptyRepository` |
| C02 | P1 | Student detail page: found, not found, non-numeric id | same as C01 | `studentRepository.getOne(7)` → student; `getOne(99)` → **thenThrow** `EntityNotFoundException` | `verify(studentRepository, never()).getOne(anyInt())` | `c02StudentFound`, `c02StudentNotFound`, `c02StudentNonNumericId` |
| C03 | P1 | editPost create (id=0): saved entity checked; DB constraint error → "not valid" message | same as C01 | `bindingResult.hasErrors()` → false; `groupRepository.getOne(1)` → group; `studentRepository.saveAndFlush(any)` → student / **thenThrow** `DataIntegrityViolationException` | `verify(studentRepository).saveAndFlush(captor.capture())` + **ArgumentCaptor** | `c03EditPostCreatesStudent`, `c03EditPostCreateInvalidData` |
| C04 | P1 | editPost update: existing student updated; missing student → "not found", no save | same as C01 | `studentRepository.existsById(5)` → true / `existsById(42)` → false; `getOne(5)`; `groupRepository.getOne(1)`; `saveAndFlush` → student | `verify(studentRepository, times(1)).existsById(5)`, `verify(studentRepository, never()).saveAndFlush(any)` | `c04EditPostUpdatesStudent`, `c04EditPostUpdateNotFound` |
| C05 | P2 StudentController(MVC)–GroupServiceImpl | editGet loads group list via real GroupService; still loads groups when student lookup fails | StudentService, GroupRepository, Logger, BindingResult | `groupRepository.findAll()` → groups; `studentService.findByIdDto(9)` → **thenThrow** `EntityNotFoundException` | `verify(studentService, never()).findByIdDto(anyInt())`, `verify(groupRepository, times(1)).findAll()` | `c05EditGetNewStudentLoadsGroups`, `c05EditGetStudentNotFoundStillLoadsGroups` |
| C06 | P2 | editPost with binding errors reloads groups, never calls StudentService; valid data skips GroupService | same as C05 | `bindingResult.hasErrors()` → true / false; `groupRepository.findAll()`; `studentService.create(dto)` → dto | `verify(studentService, never()).create(any)`, `verify(studentService, never()).update(any)`, `verify(groupRepository, never()).findAll()` | `c06EditPostBindingErrorsReloadGroups`, `c06EditPostValidDataSkipsGroups` |
| C07 | P3 StudentController(REST)–StudentServiceImpl | GET /students: list and empty list | StudentRepository, GroupRepository, Logger | `studentRepository.findAll()` → 2 students / `emptyList()` | `verify(studentRepository, atLeastOnce()).findAll()` | `c07GetStudentsReturnsAll`, `c07GetStudentsEmpty` |
| C08 | P3 | GET /students/{id}: found; not found propagates | same as C07 | `studentRepository.getOne(4)` → student; `getOne(404)` → **thenThrow** `EntityNotFoundException` | – (assertThrows) | `c08GetStudentById`, `c08GetStudentByIdNotFound` |
| C09 | P3 | POST /students routing: id=0 → create; unknown id → update throws | same as C07 | `studentRepository.saveAndFlush(any)` → student; `existsById(77)` → false | `verify(studentRepository, times(1)).saveAndFlush(any)`, `verify(studentRepository, never()).existsById(any)`, `verify(studentRepository, never()).saveAndFlush(any)` | `c09SaveStudentCreates`, `c09SaveStudentUpdateNotFound` |
| C10 | P3 | POST /students update of existing student; constraint error wrapped in `EntityNotValidException` | same as C07 | `existsById(8)` → true; `getOne(8)` → student; `groupRepository.getOne(2)` → group; `saveAndFlush` → thenAnswer / **thenThrow** `DataIntegrityViolationException` | `verify(studentRepository).saveAndFlush(captor.capture())` + **ArgumentCaptor** | `c10SaveStudentUpdates`, `c10SaveStudentUpdateInvalid` |
| C11 | P4 MaxStudentsInGroupLimitValidator–StudentServiceImpl | group below limit (1) / empty (0) is valid, membership not queried | StudentRepository, GroupRepository, Logger, ConstraintValidatorContext | `studentRepository.countByGroupId(1)` → 1L; `countByGroupId(2)` → 0L | `verify(studentRepository, never()).existsStudentByIdAndGroupId(..)`, `verify(context, never()).disableDefaultConstraintViolation()` | `c11BelowLimitIsValid`, `c11EmptyGroupIsValid` |
| C12 | P4 | full group (3 = limit): member valid, outsider invalid + violation | same as C11 | `countByGroupId(1)` → 3L; `existsStudentByIdAndGroupId(5,1)` → true / `(6,1)` → false | `verify(studentRepository, times(1)).existsStudentByIdAndGroupId(5,1)`, `verify(context).disableDefaultConstraintViolation()`, `verify(context).buildConstraintViolationWithTemplate(..)` | `c12FullGroupExistingMemberIsValid`, `c12FullGroupOutsiderIsInvalid` |
| C13 | P4 | over limit (5) non-member invalid; new student (id=0) into full group invalid | same as C11 | `countByGroupId(4)` → 5L; `existsStudentByIdAndGroupId(7,4)` → false; `countByGroupId(1)` → 3L; `existsStudentByIdAndGroupId(0,1)` → false | `verify(...addPropertyNode("groupId")).addConstraintViolation()` | `c13OverLimitIsInvalid`, `c13NewStudentFullGroupIsInvalid` |
| C14 | P5 PropertyUniqueValidator–GroupCommand | new title valid; same title on same group (edit) valid | GroupService, Logger, ConstraintValidatorContext | `groupService.findByTitle("KB-99")` → null; `findByTitle("KB-21")` → group(3) | `verify(groupService, times(1)).findByTitle("KB-99")`, `verify(context, never()).disableDefaultConstraintViolation()` | `c14NewTitleIsValid`, `c14SameGroupSameTitleIsValid` |
| C15 | P5 | duplicate title rejected with violation on `title`; unregistered DTO type ignored | same as C14 | `groupService.findByTitle("KB-21")` → group(3) | `verify(context).disableDefaultConstraintViolation()`, `verify(...).addPropertyNode("title")`, `verify(groupService, never()).findByTitle(anyString())` | `c15DuplicateTitleIsInvalid`, `c15UnregisteredTypeIsIgnored` |
| C16 | P6 GroupCommand–GroupServiceImpl | check(): unknown title → true; same id → true | GroupRepository, Logger | `groupRepository.findByTitle("KB-99")` → null; `findByTitle("KB-21")` → group(4) | `verify(groupRepository, times(1)).findByTitle("KB-99")` | `c16UnknownTitlePasses`, `c16SameIdPasses` |
| C17 | P6 | check(): title owned by other id → false; non-numeric id → `NumberFormatException` | same as C16 | `groupRepository.findByTitle("KB-21")` → group(4) | – (assertFalse / assertThrows) | `c17OtherIdFails`, `c17NonNumericIdThrows` |
| C18 | P7 AuditoryAndTimeUniqueValidator–TimetableItemServiceImpl | free slot valid (date parsed and passed through); slot of same item valid | TimetableItemRepository, Teacher/Subject/Auditory/Lecture/Group repositories, Logger, ConstraintValidatorContext | `timetableItemRepository.findByAuditoryIdAndLectureIdAndDate(3,4,DATE)` → null / item(12) | `verify(timetableItemRepository).findByAuditoryIdAndLectureIdAndDate(eq(3), eq(4), captor.capture())` + **ArgumentCaptor**, `verify(context, never()).disableDefaultConstraintViolation()` | `c18FreeSlotIsValid`, `c18SameItemIsValid` |
| C19 | P7 | busy slot rejected with violation on `auditoryId`; missing date → NPE before service call | same as C18 | `findByAuditoryIdAndLectureIdAndDate(3,4,DATE)` → item(12) | `verify(context).disableDefaultConstraintViolation()`, `verify(...).addPropertyNode("auditoryId")`, `verify(timetableItemRepository, never()).findByAuditoryIdAndLectureIdAndDate(..)` | `c19BusySlotIsInvalid`, `c19MissingDateThrows` |
| C20 | P8 TimetableItemServiceImpl–ConverterToDtoService | findByIdDto: full item converted; item without relations → null titles / 0 ids | TimetableItemRepository, Teacher/Subject/Auditory/Lecture/Group repositories, Logger | `timetableItemRepository.getOne(1)` → full item; `getOne(2)` → bare item | – (assertions on converted DTO) | `c20FindByIdDtoFullItem`, `c20FindByIdDtoEmptyRelations` |
| C21 | P8 | findAllDto converts all; findAllByFilters uses a Specification | same as C20 | `timetableItemRepository.findAll()` → 2 items; `findAll(any(TimetableItemSpecification))` → 1 item | `verify(timetableItemRepository, times(1)).findAll(any(TimetableItemSpecification.class))` | `c21FindAllDto`, `c21FindAllByFilters` |
| C22 | P8 | create saves entity built from DTO; DB error wrapped; id≠0 rejected without save | same as C20 | `subjectRepository.getOne(2)` → subject; `groupRepository.getOne(6)` → group; `timetableItemRepository.saveAndFlush(any)` → item(20) / **thenThrow** `DataIntegrityViolationException` | `verify(timetableItemRepository).saveAndFlush(captor.capture())` + **ArgumentCaptor**, `verify(timetableItemRepository, times(1)).saveAndFlush(any)` | `c22CreateSavesAndConverts`, `c22CreateErrors` |
| C23 | P8 | update existing item (reloaded with getOne); missing item → not found, no save | same as C20 | `timetableItemRepository.existsById(9)` → true / `existsById(404)` → false; `getOne(9)` → item; `groupRepository.getOne(6)`; `saveAndFlush` → thenAnswer | `verify(timetableItemRepository).getOne(9)`, `verify(timetableItemRepository, never()).saveAndFlush(any)` | `c23UpdateExisting`, `c23UpdateMissing` |
| C24 | P9 GroupController(REST)–GroupServiceImpl | GET /groups and /groups/{id}; missing id propagates | GroupRepository, Logger | `groupRepository.findAll()` → 2 groups; `getOne(2)` → group; `getOne(404)` → **thenThrow** `EntityNotFoundException` | – (assertThrows) | `c24GetGroups`, `c24GetGroupByIdNotFound` |
| C25 | P9 | POST /groups create + update; update of missing id throws; constraint error wrapped | same as C24 | `groupRepository.saveAndFlush(any)` → group(30), group(31) / **thenThrow** `DataIntegrityViolationException`; `existsById(31)` → true / `existsById(99)` → false; `getOne(31)` → group | `verify(groupRepository, times(2)).saveAndFlush(captor.capture())` + **ArgumentCaptor**, `verify(groupRepository, never()).getOne(99)` | `c25SaveGroupCreateAndUpdate`, `c25SaveGroupErrors` |

**Totals:** 9 pairs, 25 cases, 51 `@Test` methods (every case has at least one positive and one negative/edge test), 39 `verify()` calls.
