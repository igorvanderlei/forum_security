package br.edu.ufape.seginf.forum.service;

import br.edu.ufape.seginf.forum.dto.CreateTopicRequest;
import br.edu.ufape.seginf.forum.dto.UpdateTopicRequest;
import br.edu.ufape.seginf.forum.model.Topic;
import br.edu.ufape.seginf.forum.model.TopicStatus;
import br.edu.ufape.seginf.forum.model.User;
import br.edu.ufape.seginf.forum.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final UserService userService;

    @Transactional
    public Topic create(CreateTopicRequest request, String username) {

        User author = userService.findByUsername(username);

        Topic topic = Topic.builder()
                .title(request.title().trim())
                .content(request.content().trim())
                .author(author)
                .status(TopicStatus.OPEN)
                .build();

        return topicRepository.save(topic);
    }

    @Transactional(readOnly = true)
    public List<Topic> findAllVisible() {
        return topicRepository.findByDeletedAtIsNull();
    }

    @Transactional(readOnly = true)
    public Topic findById(Long id) {
        return topicRepository.findById(id)
                .filter(topic -> topic.getDeletedAt() == null)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tópico não encontrado")
                );
    }

    @Transactional
    public Topic update(Long id, UpdateTopicRequest request) {

        Topic topic = findById(id);

        topic.setTitle(request.title().trim());
        topic.setContent(request.content().trim());
        topic.setUpdatedAt(Instant.now());

        return topicRepository.save(topic);
    }

    @Transactional
    public Topic lock(Long id) {

        Topic topic = findById(id);

        topic.setStatus(TopicStatus.LOCKED);
        topic.setUpdatedAt(Instant.now());

        return topicRepository.save(topic);
    }

    @Transactional
    public Topic unlock(Long id) {

        Topic topic = findById(id);

        topic.setStatus(TopicStatus.OPEN);
        topic.setUpdatedAt(Instant.now());

        return topicRepository.save(topic);
    }

    @Transactional
    public Topic delete(Long id, String deletedBy) {

        Topic topic = findById(id);

        topic.setStatus(TopicStatus.DELETED);
        topic.setDeletedAt(Instant.now());
        topic.setDeletedBy(deletedBy);
        topic.setUpdatedAt(Instant.now());

        return topicRepository.save(topic);
    }
}
