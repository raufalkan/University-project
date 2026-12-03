package ua.com.foxminded.task.homework;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

import ua.com.foxminded.task.homework.hw3.integration.P1StudentControllerStudentServicePairTest;
import ua.com.foxminded.task.homework.hw3.integration.P2StudentControllerGroupServicePairTest;
import ua.com.foxminded.task.homework.hw3.integration.P3StudentRestControllerStudentServicePairTest;
import ua.com.foxminded.task.homework.hw3.integration.P4MaxStudentsValidatorStudentServicePairTest;
import ua.com.foxminded.task.homework.hw3.integration.P5PropertyUniqueValidatorGroupCommandPairTest;
import ua.com.foxminded.task.homework.hw3.integration.P6GroupCommandGroupServicePairTest;
import ua.com.foxminded.task.homework.hw3.integration.P7AuditoryTimeValidatorTimetableServicePairTest;
import ua.com.foxminded.task.homework.hw3.integration.P8TimetableServiceConverterPairTest;
import ua.com.foxminded.task.homework.hw3.integration.P9GroupRestControllerGroupServicePairTest;

@Suite
@SuiteDisplayName("HW3 suite (pair-wise integration with Mockito)")
@SelectClasses({
        P1StudentControllerStudentServicePairTest.class,
        P2StudentControllerGroupServicePairTest.class,
        P3StudentRestControllerStudentServicePairTest.class,
        P4MaxStudentsValidatorStudentServicePairTest.class,
        P5PropertyUniqueValidatorGroupCommandPairTest.class,
        P6GroupCommandGroupServicePairTest.class,
        P7AuditoryTimeValidatorTimetableServicePairTest.class,
        P8TimetableServiceConverterPairTest.class,
        P9GroupRestControllerGroupServicePairTest.class
})
public class Hw3Suite {
}
