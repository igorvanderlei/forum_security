package br.edu.ufape.seginf.forum.security;

import br.edu.ufape.seginf.forum.model.Topic;
import br.edu.ufape.seginf.forum.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TopicSecurity {

    private final TopicRepository topicRepository;

    public boolean isOwner(Long topicId, String username) {

        Topic topic = topicRepository.findById(topicId)
                .orElse(null);

        if (topic == null) {
            return false;
        }

        if (topic.getDeletedAt() != null) {
            return false;
        }

        return topic.getAuthor()
                .getUsername()
                .equals(username);
    }
}
