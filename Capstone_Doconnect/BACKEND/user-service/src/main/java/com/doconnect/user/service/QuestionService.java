package com.doconnect.user.service;

import com.doconnect.user.config.NotificationClient;
import com.doconnect.user.dto.AnswerDTO;
import com.doconnect.user.dto.CommentDTO;
import com.doconnect.user.dto.QuestionDTO;
import com.doconnect.user.exception.QuestionClosedException;
import com.doconnect.user.exception.ResourceNotFoundException;
import com.doconnect.user.exception.UnauthorizedException;
import com.doconnect.user.model.Answer;
import com.doconnect.user.model.Comment;
import com.doconnect.user.model.Question;
import com.doconnect.user.model.User;
import com.doconnect.user.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final NotificationClient notificationClient;

    // Creates a new question for the given user and notifies admin via notification service
    @Transactional
    public QuestionDTO.QuestionResponse createQuestion(QuestionDTO.CreateRequest request, String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Question question = Question.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .tags(request.getTags())
            .user(user)
            .approved(false)
            .closed(false)
            .status(Question.QuestionStatus.PENDING)
            .build();

        question = questionRepository.save(question);

        // Notify admin via notification service
        try {
            Map<String, String> payload = new HashMap<>();
            payload.put("questionId", question.getId().toString());
            payload.put("title", question.getTitle());
            payload.put("askedBy", username);
            notificationClient.notifyNewQuestion(payload);
        } catch (Exception e) {
            log.warn("Failed to send notification: {}", e.getMessage());
        }

        return mapToQuestionResponse(question, false);
    }

    // Returns all questions that are approved and not closed
    public List<QuestionDTO.QuestionResponse> getApprovedQuestions() {
        return questionRepository.findByApprovedTrueAndClosedFalse()
            .stream()
            .map(q -> mapToQuestionResponse(q, false))
            .collect(Collectors.toList());
    }

    // Fetches a single question by ID along with its approved answers
    public QuestionDTO.QuestionResponse getQuestionById(Long id) {
        Question question = questionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Question", id));
        return mapToQuestionResponse(question, true);
    }

    // Searches approved questions by keyword in title or description
    public List<QuestionDTO.QuestionResponse> searchQuestions(String keyword) {
        return questionRepository.searchQuestions(keyword)
            .stream()
            .map(q -> mapToQuestionResponse(q, false))
            .collect(Collectors.toList());
    }

    // Returns all questions posted by the given user
    public List<QuestionDTO.QuestionResponse> getMyQuestions(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return questionRepository.findByUserId(user.getId())
            .stream()
            .map(q -> mapToQuestionResponse(q, false))
            .collect(Collectors.toList());
    }

    // Updates title, description, or tags of a question and resets its approval status to PENDING
    @Transactional
    public QuestionDTO.QuestionResponse updateQuestion(Long id, QuestionDTO.UpdateRequest request, String username) {
        Question question = questionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Question", id));

        if (!question.getUser().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only update your own questions");
        }

        if (request.getTitle() != null) question.setTitle(request.getTitle());
        if (request.getDescription() != null) question.setDescription(request.getDescription());
        if (request.getTags() != null) question.setTags(request.getTags());
        question.setApproved(false); // Reset approval on edit
        question.setStatus(Question.QuestionStatus.PENDING);

        return mapToQuestionResponse(questionRepository.save(question), false);
    }

    // Deletes a question if the requester is the owner or an admin
    @Transactional
    public void deleteQuestion(Long id, String username) {
        Question question = questionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Question", id));

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!question.getUser().getUsername().equals(username) && user.getRole() != User.UserRole.ADMIN) {
            throw new UnauthorizedException("Not authorized to delete this question");
        }

        questionRepository.delete(question);
    }

    // Adds an answer to an approved, open question and notifies admin
    @Transactional
    public AnswerDTO.AnswerResponse addAnswer(Long questionId, AnswerDTO.CreateRequest request, String username) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new ResourceNotFoundException("Question", questionId));

        if (!question.isApproved()) {
            throw new QuestionClosedException("This question is not yet approved");
        }
        if (question.isClosed()) {
            throw new QuestionClosedException("This discussion thread is closed");
        }

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Answer answer = Answer.builder()
            .content(request.getContent())
            .question(question)
            .user(user)
            .approved(false)
            .likeCount(0)
            .build();

        answer = answerRepository.save(answer);

        // Notify admin
        try {
            Map<String, String> payload = new HashMap<>();
            payload.put("answerId", answer.getId().toString());
            payload.put("questionTitle", question.getTitle());
            payload.put("answeredBy", username);
            notificationClient.notifyNewAnswer(payload);
        } catch (Exception e) {
            log.warn("Failed to send notification: {}", e.getMessage());
        }

        return mapToAnswerResponse(answer, false);
    }

    // Adds a comment to the specified answer by the given user
    @Transactional
    public CommentDTO.CommentResponse addComment(Long answerId, CommentDTO.CreateRequest request, String username) {
        Answer answer = answerRepository.findById(answerId)
            .orElseThrow(() -> new ResourceNotFoundException("Answer", answerId));

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Comment comment = Comment.builder()
            .content(request.getContent())
            .answer(answer)
            .user(user)
            .build();

        comment = commentRepository.save(comment);
        return mapToCommentResponse(comment);
    }

    // Toggles like/unlike on an answer and returns the updated like count and liked state
    @Transactional
    public Map<String, Object> toggleLike(Long answerId, String username) {
        Answer answer = answerRepository.findById(answerId)
            .orElseThrow(() -> new ResourceNotFoundException("Answer", answerId));

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean alreadyLiked = likeRepository.existsByUserIdAndAnswerId(user.getId(), answerId);
        Map<String, Object> result = new HashMap<>();

        if (alreadyLiked) {
            likeRepository.findByUserIdAndAnswerId(user.getId(), answerId)
                .ifPresent(likeRepository::delete);
            answer.setLikeCount(Math.max(0, answer.getLikeCount() - 1));
            result.put("liked", false);
        } else {
            com.doconnect.user.model.Like like = com.doconnect.user.model.Like.builder()
                .user(user)
                .answer(answer)
                .build();
            likeRepository.save(like);
            answer.setLikeCount(answer.getLikeCount() + 1);
            result.put("liked", true);
        }

        answerRepository.save(answer);
        result.put("likeCount", answer.getLikeCount());
        return result;
    }

    // Maps a Question entity to a response DTO, optionally including its approved answers
    private QuestionDTO.QuestionResponse mapToQuestionResponse(Question q, boolean includeAnswers) {
        List<AnswerDTO.AnswerResponse> answers = null;
        if (includeAnswers) {
            answers = answerRepository.findByQuestionIdAndApprovedTrue(q.getId())
                .stream()
                .map(a -> mapToAnswerResponse(a, true))
                .collect(Collectors.toList());
        }

        int answerCount = (includeAnswers && answers != null)
            ? answers.size()
            : (int) answerRepository.countByQuestionId(q.getId());

        return QuestionDTO.QuestionResponse.builder()
            .id(q.getId())
            .title(q.getTitle())
            .description(q.getDescription())
            .tags(q.getTags())
            .status(q.getStatus())
            .approved(q.isApproved())
            .closed(q.isClosed())
            .userId(q.getUser().getId())
            .username(q.getUser().getUsername())
            .answerCount(answerCount)
            .createdAt(q.getCreatedAt())
            .updatedAt(q.getUpdatedAt())
            .answers(answers)
            .build();
    }

    // Maps an Answer entity to a response DTO, optionally including its comments
    private AnswerDTO.AnswerResponse mapToAnswerResponse(Answer a, boolean includeComments) {
        List<CommentDTO.CommentResponse> comments = null;
        if (includeComments) {
            comments = commentRepository.findByAnswerId(a.getId())
                .stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());
        }

        return AnswerDTO.AnswerResponse.builder()
            .id(a.getId())
            .content(a.getContent())
            .likeCount(a.getLikeCount())
            .approved(a.isApproved())
            .questionId(a.getQuestion().getId())
            .userId(a.getUser().getId())
            .username(a.getUser().getUsername())
            .createdAt(a.getCreatedAt())
            .updatedAt(a.getUpdatedAt())
            .comments(comments)
            .build();
    }

    // Maps a Comment entity to its response DTO
    private CommentDTO.CommentResponse mapToCommentResponse(Comment c) {
        return CommentDTO.CommentResponse.builder()
            .id(c.getId())
            .content(c.getContent())
            .answerId(c.getAnswer().getId())
            .userId(c.getUser().getId())
            .username(c.getUser().getUsername())
            .createdAt(c.getCreatedAt())
            .build();
    }
}