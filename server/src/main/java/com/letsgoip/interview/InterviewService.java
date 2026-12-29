package com.letsgoip.interview;

import com.letsgoip.global.ApiException;
import com.letsgoip.interview.InterviewResponse.QuestionResponse;
import com.letsgoip.school.Field;
import com.letsgoip.user.User;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Service
public class InterviewService {

    private final InterviewAnswerRepository answerRepository;
    private final List<InterviewQuestion> questions;

    public InterviewService(InterviewAnswerRepository answerRepository, JsonMapper jsonMapper) throws IOException {
        this.answerRepository = answerRepository;
        try (InputStream file = new ClassPathResource("data/interview-questions.json").getInputStream()) {
            questions = List.copyOf(jsonMapper.readValue(file, new TypeReference<List<InterviewQuestion>>() {
            }));
        }
    }

    /** 목표 학과의 분야 질문을 먼저, 모두에게 보여주는 질문을 그다음에 준다. 다른 분야의 질문은 주지 않는다. */
    public InterviewResponse getQuestions(User user) {
        String department = user.getDepartment() == null || user.getDepartment().isBlank() ? null : user.getDepartment();
        Field field = department == null ? null : Field.mainOf(department);
        Map<Long, String> answers = answerRepository.findAllByUserId(user.getId()).stream()
                .collect(Collectors.toMap(InterviewAnswer::getQuestionId, InterviewAnswer::getText));
        return new InterviewResponse(department, Stream.concat(
                        questions.stream().filter(question -> question.field() != null && question.field() == field),
                        questions.stream().filter(question -> question.field() == null))
                .map(question -> toResponse(question, department, answers.get(question.id())))
                .toList());
    }

    /** 내용을 비워서 저장하면 답변을 지운다. */
    public void saveAnswer(User user, Long questionId, String text) {
        if (questions.stream().noneMatch(question -> question.id().equals(questionId))) {
            throw new ApiException(HttpStatus.NOT_FOUND, "질문을 찾지 못했어요.");
        }
        Optional<InterviewAnswer> answer = answerRepository.findByUserIdAndQuestionId(user.getId(), questionId);
        if (text.isBlank()) {
            answer.ifPresent(answerRepository::delete);
        } else if (answer.isPresent()) {
            change(answer.get(), text);
        } else {
            create(user, questionId, text);
        }
    }

    /** 첫 저장이 동시에 두 번 오면 하나는 실패하므로, 먼저 저장된 답변의 내용을 바꾼다. */
    private void create(User user, Long questionId, String text) {
        try {
            answerRepository.saveAndFlush(new InterviewAnswer(user.getId(), questionId, text));
        } catch (DataIntegrityViolationException e) {
            change(answerRepository.findByUserIdAndQuestionId(user.getId(), questionId).orElseThrow(() -> e), text);
        }
    }

    private void change(InterviewAnswer answer, String text) {
        answer.changeText(text);
        answerRepository.save(answer);
    }

    private QuestionResponse toResponse(InterviewQuestion question, String department, String answer) {
        return new QuestionResponse(question.id(), question.type().getLabel(),
                question.question().replace("{department}", department == null ? "지원한 학과" : department),
                question.tip(), question.type().getFollowUp(), answer);
    }
}
