package com.edusphere.repository;

import com.edusphere.entity.Course;
import com.edusphere.entity.Enrollment;
import com.edusphere.entity.Role;
import com.edusphere.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// A second student_id/course_id enrollment must violate the unique constraint defined on
// the Enrollment entity, rather than silently creating a duplicate row.
@DataJpaTest
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class EnrollmentRepositoryTest {

    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CourseRepository courseRepository;

    @Test
    void duplicateStudentCourseEnrollmentViolatesUniqueConstraint() {
        User instructor = userRepository.save(User.builder()
                .name("Marcus Boateng").email("marcus@example.com").passwordHash("hash")
                .role(Role.INSTRUCTOR).build());
        User student = userRepository.save(User.builder()
                .name("Diego Alvarez").email("diego@example.com").passwordHash("hash")
                .role(Role.STUDENT).build());
        Course course = courseRepository.save(Course.builder()
                .title("Music Production Basics").description("desc").category("Music")
                .price(new BigDecimal("44.99")).instructor(instructor).published(true).build());

        enrollmentRepository.saveAndFlush(Enrollment.builder()
                .student(student).course(course).progressPercent(0).completed(false).build());

        Enrollment duplicate = Enrollment.builder()
                .student(student).course(course).progressPercent(10).completed(false).build();

        assertThatThrownBy(() -> enrollmentRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findByStudentIdAndCourseIdFindsExistingEnrollment() {
        User instructor = userRepository.save(User.builder()
                .name("Rachel Kim").email("rachel2@example.com").passwordHash("hash")
                .role(Role.INSTRUCTOR).build());
        User student = userRepository.save(User.builder()
                .name("Tom Whitfield").email("tom@example.com").passwordHash("hash")
                .role(Role.STUDENT).build());
        Course course = courseRepository.save(Course.builder()
                .title("Portrait Photography").description("desc").category("Photography")
                .price(new BigDecimal("29.99")).instructor(instructor).published(true).build());

        enrollmentRepository.save(Enrollment.builder()
                .student(student).course(course).progressPercent(50).completed(false).build());

        assertThat(enrollmentRepository.findByStudentIdAndCourseId(student.getId(), course.getId())).isPresent();
    }
}
