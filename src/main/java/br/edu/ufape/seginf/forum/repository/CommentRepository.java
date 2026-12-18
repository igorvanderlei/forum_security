package br.edu.ufape.seginf.forum.repository;

import br.edu.ufape.seginf.forum.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByTopicIdAndDeletedAtIsNull(Long topicId);
}
