package com.edusphere.config;

import com.edusphere.entity.*;
import com.edusphere.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Populates the database with demo data on first boot (dev convenience only - skipped once
 * any course row exists, so it never clobbers real data in prod).
 *
 * Seeded login credentials, all passwords BCrypt-hashed before storage:
 *   Admin:       admin@edusphere.com       / Admin@123
 *   Instructor:  instructor1@edusphere.com / Instructor@123  (Rachel Kim)
 *   Instructor:  instructor2@edusphere.com / Instructor@123  (Marcus Boateng)
 *   Student:     student1@edusphere.com    / Student@123     (Aisha Khan)
 *   Student:     student2@edusphere.com    / Student@123     (Diego Alvarez)
 *   Student:     student3@edusphere.com    / Student@123     (Priya Nair)
 *   Student:     student4@edusphere.com    / Student@123     (Tom Whitfield)
 *   Student:     student5@edusphere.com    / Student@123     (Yuki Tanaka)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (courseRepository.count() > 0) {
            log.info("Seed data already present, skipping DataSeeder");
            return;
        }

        log.info("Seeding EduSphere demo data...");

        User admin = userRepository.save(user("Olivia Grant", "admin@edusphere.com", "Admin@123", Role.ADMIN));

        User instructor1 = userRepository.save(user("Rachel Kim", "instructor1@edusphere.com", "Instructor@123", Role.INSTRUCTOR));
        User instructor2 = userRepository.save(user("Marcus Boateng", "instructor2@edusphere.com", "Instructor@123", Role.INSTRUCTOR));

        User student1 = userRepository.save(user("Aisha Khan", "student1@edusphere.com", "Student@123", Role.STUDENT));
        User student2 = userRepository.save(user("Diego Alvarez", "student2@edusphere.com", "Student@123", Role.STUDENT));
        User student3 = userRepository.save(user("Priya Nair", "student3@edusphere.com", "Student@123", Role.STUDENT));
        User student4 = userRepository.save(user("Tom Whitfield", "student4@edusphere.com", "Student@123", Role.STUDENT));
        User student5 = userRepository.save(user("Yuki Tanaka", "student5@edusphere.com", "Student@123", Role.STUDENT));

        Course webDev = courseRepository.save(course(
                "Full-Stack Web Development with Spring Boot and React",
                "Build and deploy a production-style full-stack application from scratch: REST APIs, JWT auth, "
                        + "relational modelling and a React front end, all in one project-based course.",
                "Web Development", new BigDecimal("49.99"), instructor1));
        Course dataSci = courseRepository.save(course(
                "Practical Data Science with Python",
                "A hands-on introduction to pandas, NumPy and scikit-learn, built around real datasets rather "
                        + "than toy examples. Ends with a small end-to-end predictive modelling project.",
                "Data Science", new BigDecimal("59.99"), instructor2));
        Course uiDesign = courseRepository.save(course(
                "UI/UX Design Fundamentals",
                "Learn the principles behind interfaces people actually enjoy using - visual hierarchy, color "
                        + "theory, spacing systems and usability testing, with Figma exercises throughout.",
                "Design", new BigDecimal("34.99"), instructor1));
        Course business = courseRepository.save(course(
                "Startup Finance for Non-Finance Founders",
                "Cash flow, runway, cap tables and unit economics explained without the jargon, for founders "
                        + "who'd rather be building product than reading a finance textbook.",
                "Business", new BigDecimal("39.99"), instructor2));
        Course photography = courseRepository.save(course(
                "Portrait Photography: Light, Composition, Edit",
                "A field-to-editing-room course covering natural and artificial light setups, posing direction, "
                        + "and a complete Lightroom workflow for portrait work.",
                "Photography", new BigDecimal("29.99"), instructor1));
        Course music = courseRepository.save(course(
                "Music Production Basics with Ableton Live",
                "Go from an empty project to a finished track: MIDI programming, mixing fundamentals, and the "
                        + "handful of plugins that cover most of what you'll actually need.",
                "Music", new BigDecimal("44.99"), instructor2));
        Course advancedWebDev = courseRepository.save(course(
                "Advanced Spring Security and OAuth2",
                "Deep dive into Spring Security's filter chain, JWT and OAuth2 resource server setups, and "
                        + "common authorization pitfalls in multi-tenant applications.",
                "Web Development", new BigDecimal("64.99"), instructor1));

        seedLessons(webDev, List.of(
                "Project Setup and Architecture Overview",
                "Modelling the Domain with JPA",
                "Securing the API with JWT",
                "Building the React Front End",
                "Deploying with Docker"));
        seedLessons(dataSci, List.of(
                "Environment Setup and pandas Basics",
                "Cleaning and Exploring Real Datasets",
                "Visualization with matplotlib and seaborn",
                "Intro to scikit-learn"));
        seedLessons(uiDesign, List.of(
                "Visual Hierarchy and Layout",
                "Color Theory for Interfaces",
                "Typography Systems",
                "Usability Testing Basics"));
        seedLessons(business, List.of(
                "Reading a Cash Flow Statement",
                "Understanding Runway and Burn Rate",
                "Cap Tables Explained"));
        seedLessons(photography, List.of(
                "Understanding Natural Light",
                "Posing and Directing Subjects",
                "Off-Camera Flash Basics",
                "Lightroom Editing Workflow"));
        seedLessons(music, List.of(
                "Your First Project in Ableton",
                "MIDI Programming Fundamentals",
                "Mixing Basics: EQ and Compression",
                "Arranging a Full Track"));
        seedLessons(advancedWebDev, List.of(
                "Walking Through the Security Filter Chain",
                "OAuth2 Resource Server Setup",
                "Multi-Tenant Authorization Patterns"));

        enroll(student1, webDev, 80, false);
        enroll(student2, webDev, 100, true);
        enroll(student3, webDev, 15, false);
        enroll(student1, dataSci, 45, false);
        enroll(student4, dataSci, 100, true);
        enroll(student2, uiDesign, 60, false);
        enroll(student5, uiDesign, 100, true);
        enroll(student3, business, 10, false);
        enroll(student4, photography, 30, false);
        enroll(student5, music, 100, true);
        enroll(student1, advancedWebDev, 5, false);

        Quiz webDevQuiz = quizRepository.save(Quiz.builder().course(webDev).title("Spring Boot Fundamentals Check").build());
        questionRepository.saveAll(List.of(
                question(webDevQuiz, "Which annotation marks a class as a JPA entity?",
                        "@Entity", "@Table", "@Component", "@Document", 'A'),
                question(webDevQuiz, "What HTTP status code indicates a successful resource creation?",
                        "200", "201", "204", "409", 'B'),
                question(webDevQuiz, "Which fetch type should collections default to, to avoid loading unneeded data?",
                        "EAGER", "LAZY", "IMMEDIATE", "DEFERRED", 'B'),
                question(webDevQuiz, "Which Spring Security component verifies a JWT on each request in a stateless setup?",
                        "A session filter", "A custom OncePerRequestFilter", "The DispatcherServlet", "A JPA repository", 'B'),
                question(webDevQuiz, "What does idempotent mean for an HTTP method like PUT?",
                        "It can only be called once", "Repeating it has the same effect as calling it once",
                        "It always returns 200", "It requires authentication", 'B')));

        review(student1, webDev, 5, "Clear explanations and the project actually resembles real work, not a toy app.");
        review(student2, webDev, 4, "Solid course, wish the deployment section went a bit deeper into CI/CD.");
        review(student1, dataSci, 4, "Good pacing for someone coming from a non-CS background.");
        review(student4, dataSci, 5, "Finally a data science course that uses messy, realistic datasets.");
        review(student2, uiDesign, 5, "Changed how I think about spacing and hierarchy. Recommended.");
        review(student5, uiDesign, 3, "Decent content but could use more Figma walkthroughs.");
        review(student5, music, 5, "Went from zero to a finished track in a weekend.");

        log.info("Seed data created: {} users, {} courses", userRepository.count(), courseRepository.count());
    }

    private User user(String name, String email, String rawPassword, Role role) {
        return User.builder()
                .name(name)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(role)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private Course course(String title, String description, String category, BigDecimal price, User instructor) {
        return Course.builder()
                .title(title)
                .description(description)
                .category(category)
                .price(price)
                .thumbnailUrl(null)
                .instructor(instructor)
                .published(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private void seedLessons(Course course, List<String> titles) {
        int order = 1;
        for (String title : titles) {
            lessonRepository.save(Lesson.builder()
                    .course(course)
                    .title(title)
                    .content("Lesson content placeholder for \"" + title + "\" - video and written notes go here.")
                    .videoUrl("https://videos.edusphere.dev/" + slug(course.getTitle()) + "/" + slug(title))
                    .orderIndex(order++)
                    .build());
        }
    }

    private void enroll(User student, Course course, int progress, boolean completed) {
        enrollmentRepository.save(Enrollment.builder()
                .student(student)
                .course(course)
                .progressPercent(progress)
                .completed(completed)
                .enrolledAt(LocalDateTime.now().minusDays((long) (Math.random() * 30)))
                .build());
    }

    private Question question(Quiz quiz, String text, String a, String b, String c, String d, char correct) {
        return Question.builder()
                .quiz(quiz)
                .text(text)
                .optionA(a)
                .optionB(b)
                .optionC(c)
                .optionD(d)
                .correctOption(correct)
                .build();
    }

    private void review(User student, Course course, int rating, String comment) {
        reviewRepository.save(Review.builder()
                .student(student)
                .course(course)
                .rating(rating)
                .comment(comment)
                .createdAt(LocalDateTime.now().minusDays((long) (Math.random() * 20)))
                .build());
    }

    private String slug(String text) {
        return text.toLowerCase().replaceAll("[^a-z0-9]+", "-");
    }
}
