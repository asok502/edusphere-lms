package com.edusphere.dto;

import com.edusphere.entity.Question;
import com.edusphere.entity.Quiz;

import java.util.List;

public final class QuizMapper {

    private QuizMapper() {
    }

    public static QuestionDto toDto(Question question) {
        return QuestionDto.builder()
                .id(question.getId())
                .text(question.getText())
                .optionA(question.getOptionA())
                .optionB(question.getOptionB())
                .optionC(question.getOptionC())
                .optionD(question.getOptionD())
                .build();
    }

    public static QuizDto toDto(Quiz quiz, List<Question> questions) {
        return QuizDto.builder()
                .id(quiz.getId())
                .courseId(quiz.getCourse().getId())
                .title(quiz.getTitle())
                .questions(questions.stream().map(QuizMapper::toDto).toList())
                .build();
    }
}
