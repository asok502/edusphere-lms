package com.edusphere.repository;

import com.edusphere.entity.Course;
import com.edusphere.entity.Role;
import com.edusphere.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CourseRepositoryTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByCategoryAndPublishedTrueOnlyReturnsMatchingPublishedCourses() {
        User instructor = userRepository.save(User.builder()
                .name("Rachel Kim")
                .email("rachel@example.com")
                .passwordHash("hash")
                .role(Role.INSTRUCTOR)
                .build());

        courseRepository.save(Course.builder()
                .title("React From Scratch").description("desc").category("Web Development")
                .price(new BigDecimal("29.99")).instructor(instructor).published(true).build());
        courseRepository.save(Course.builder()
                .title("Unpublished Draft").description("desc").category("Web Development")
                .price(new BigDecimal("19.99")).instructor(instructor).published(false).build());
        courseRepository.save(Course.builder()
                .title("Intro to Painting").description("desc").category("Design")
                .price(new BigDecimal("9.99")).instructor(instructor).published(true).build());

        List<Course> webDevCourses = courseRepository.findByCategoryAndPublishedTrue("Web Development");

        assertThat(webDevCourses).hasSize(1);
        assertThat(webDevCourses.get(0).getTitle()).isEqualTo("React From Scratch");
    }
}
