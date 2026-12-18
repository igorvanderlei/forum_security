package br.edu.ufape.seginf.forum.service;

import br.edu.ufape.seginf.forum.dto.CreateCommentRequest;
import br.edu.ufape.seginf.forum.dto.UpdateCommentRequest;
import br.edu.ufape.seginf.forum.model.Comment;
import br.edu.ufape.seginf.forum.model.Topic;
import br.edu.ufape.seginf.forum.model.TopicStatus;
import br.edu.ufape.seginf.forum.model.User;
import br.edu.ufape.seginf.forum.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TopicService topicService;
    private final UserService userService;

    @Transactional
    public Comment create(
            Long topicId,
            CreateCommentRequest request,
            String username
    ) {

        Topic topic = topicService.findById(topicId);

        if (topic.getStatus() != TopicStatus.OPEN) {
            throw new IllegalStateException(
                    "Tópico não aceita novos comentários"
            );
        }

        User author = userService.findByUsername(username);

        Comment comment = Comment.builder()
                .topic(topic)
                .author(author)
                .content(request.content().trim())
                .build();

        return commentRepository.save(comment);
    }

    @Transactional(readOnly = true)
    public List<Comment> findByTopic(Long topicId) {
        return commentRepository.findByTopicIdAndDeletedAtIsNull(topicId);
    }

    @Transactional(readOnly = true)
    public Comment findById(Long id) {
        return commentRepository.findById(id)
                .filter(comment -> comment.getDeletedAt() == null)
                .orElseThrow(() ->
                        new IllegalArgumentException("Comentário não encontrado")
                );
    }

    @Transactional
    public Comment update(Long id, UpdateCommentRequest request) {

        Comment comment = findById(id);

        comment.setContent(request.content().trim());
        comment.setUpdatedAt(Instant.now());

        return commentRepository.save(comment);
    }

    @Transactional
    public Comment delete(Long id, String deletedBy) {

        Comment comment = findById(id);

        comment.setDeletedAt(Instant.now());
        comment.setDeletedBy(deletedBy);
        comment.setUpdatedAt(Instant.now());

        return commentRepository.save(comment);
    }
}
