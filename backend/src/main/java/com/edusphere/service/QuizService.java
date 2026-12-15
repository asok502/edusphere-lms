package com.edusphere.service;

import com.edusphere.dto.AnswerSubmission;
import com.edusphere.dto.QuizDto;
import com.edusphere.dto.QuizMapper;
import com.edusphere.dto.QuizSubmitRequest;
import com.edusphere.dto.QuizSubmitResult;
import com.edusphere.entity.Question;
import com.edusphere.entity.Quiz;
import com.edusphere.entity.QuizSubmission;
import com.edusphere.entity.User;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.QuestionRepository;
import com.edusphere.repository.QuizRepository;
import com.edusphere.repository.QuizSubmissionRepository;
import com.edusphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public QuizDto getQuizForCourse(Long courseId) {
        Quiz quiz = quizRepository.findFirstByCourseId(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("No quiz found for this course"));
        List<Question> questions = questionRepository.findByQuizId(quiz.getId());
        return QuizMapper.toDto(quiz, questions);
    }

    @Transactional
    public QuizSubmitResult submitQuiz(Long quizId, QuizSubmitRequest request, Long studentId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        List<Question> questions = questionRepository.findByQuizId(quizId);
        Map<Long, Question> byId = questions.stream().collect(Collectors.toMap(Question::getId, q -> q));
        int score = 0;
        for (AnswerSubmission answer : request.getAnswers()) {
            Question question = byId.get(answer.getQuestionId());
            if (question == null) {
                continue;
            }
            char selected = Character.toUpperCase(answer.getSelectedOption().charAt(0));
            if (selected == Character.toUpperCase(question.getCorrectOption())) {
                score++;
            }
        }

        QuizSubmission submission = QuizSubmission.builder()
                .quiz(quiz)
                .student(student)
                .score(score)
                .build();
        submission = quizSubmissionRepository.save(submission);

        return QuizSubmitResult.builder()
                .quizId(quizId)
                .score(score)
                .totalQuestions(questions.size())
                .submittedAt(submission.getSubmittedAt())
                .build();
    }
}
