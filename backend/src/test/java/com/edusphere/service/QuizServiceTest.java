package com.edusphere.service;

import com.edusphere.dto.AnswerSubmission;
import com.edusphere.dto.QuizSubmitRequest;
import com.edusphere.entity.Course;
import com.edusphere.entity.Question;
import com.edusphere.entity.Quiz;
import com.edusphere.entity.QuizSubmission;
import com.edusphere.entity.Role;
import com.edusphere.entity.User;
import com.edusphere.repository.QuestionRepository;
import com.edusphere.repository.QuizRepository;
import com.edusphere.repository.QuizSubmissionRepository;
import com.edusphere.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private QuizSubmissionRepository quizSubmissionRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private QuizService quizService;

    private Quiz quiz;
    private User student;
    private List<Question> questions;

    @BeforeEach
    void setUp() {
        Course course = Course.builder().id(1L).title("Spring Boot Basics").build();
        quiz = Quiz.builder().id(5L).course(course).title("Fundamentals Check").build();
        student = User.builder().id(2L).name("Priya Nair").role(Role.STUDENT).build();

        questions = List.of(
                Question.builder().id(1L).quiz(quiz).text("Q1").optionA("a").optionB("b").optionC("c").optionD("d").correctOption('A').build(),
                Question.builder().id(2L).quiz(quiz).text("Q2").optionA("a").optionB("b").optionC("c").optionD("d").correctOption('B').build(),
                Question.builder().id(3L).quiz(quiz).text("Q3").optionA("a").optionB("b").optionC("c").optionD("d").correctOption('C').build(),
                Question.builder().id(4L).quiz(quiz).text("Q4").optionA("a").optionB("b").optionC("c").optionD("d").correctOption('D').build());
    }

    @Test
    void submitQuizComputesExactScoreForMixedAnswers() {
        when(quizRepository.findById(5L)).thenReturn(Optional.of(quiz));
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(questionRepository.findByQuizId(5L)).thenReturn(questions);
        when(quizSubmissionRepository.save(any(QuizSubmission.class))).thenAnswer(invocation -> {
            QuizSubmission s = invocation.getArgument(0);
            s.setId(99L);
            s.setSubmittedAt(java.time.LocalDateTime.now());
            return s;
        });

        QuizSubmitRequest request = new QuizSubmitRequest();
        request.setAnswers(List.of(
                answer(1L, "A"),   // correct
                answer(2L, "b"),   // correct, lowercase should still match
                answer(3L, "D"),   // wrong (correct is C)
                answer(4L, "D")));  // correct

        var result = quizService.submitQuiz(5L, request, 2L);

        assertThat(result.getScore()).isEqualTo(3);
        assertThat(result.getTotalQuestions()).isEqualTo(4);
        assertThat(result.getQuizId()).isEqualTo(5L);

        ArgumentCaptor<QuizSubmission> captor = ArgumentCaptor.forClass(QuizSubmission.class);
        org.mockito.Mockito.verify(quizSubmissionRepository).save(captor.capture());
        assertThat(captor.getValue().getScore()).isEqualTo(3);
        assertThat(captor.getValue().getStudent()).isEqualTo(student);
    }

    private AnswerSubmission answer(Long questionId, String selected) {
        AnswerSubmission submission = new AnswerSubmission();
        submission.setQuestionId(questionId);
        submission.setSelectedOption(selected);
        return submission;
    }
}
