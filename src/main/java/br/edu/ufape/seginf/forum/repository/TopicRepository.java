package br.edu.ufape.seginf.forum.repository;

import br.edu.ufape.seginf.forum.model.Topic;
import br.edu.ufape.seginf.forum.model.TopicStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    List<Topic> findByDeletedAtIsNull();

    List<Topic> findByStatusAndDeletedAtIsNull(TopicStatus status);
}
