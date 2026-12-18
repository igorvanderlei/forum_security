package br.edu.ufape.seginf.forum.controller;

import br.edu.ufape.seginf.forum.dto.CreateTopicRequest;
import br.edu.ufape.seginf.forum.dto.UpdateTopicRequest;
import br.edu.ufape.seginf.forum.model.Topic;
import br.edu.ufape.seginf.forum.service.TopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @GetMapping
    public ResponseEntity<List<Topic>> findAll() {
        return ResponseEntity.ok(
                topicService.findAllVisible()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Topic> findById(
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(
                topicService.findById(id)
        );
    }

    @PostMapping
    public ResponseEntity<Topic> create(
            @Valid @RequestBody CreateTopicRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                topicService.create(
                        request,
                        authentication.getName()
                )
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize(
            "hasRole('MODERATOR') or " +
                    "@topicSecurity.isOwner(#p0, authentication.name)"
    )
    public ResponseEntity<Topic> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateTopicRequest request
    ) {
        return ResponseEntity.ok(
                topicService.update(id, request)
        );
    }

    @PatchMapping("/{id}/lock")
    @PreAuthorize(
            "hasRole('MODERATOR') or " +
                    "@topicSecurity.isOwner(#p0, authentication.name)"
    )
    public ResponseEntity<Topic> lock(
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(
                topicService.lock(id)
        );
    }

    @PatchMapping("/{id}/unlock")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<Topic> unlock(
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(
                topicService.unlock(id)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(
            "hasRole('MODERATOR') or " +
                    "@topicSecurity.isOwner(#p0, authentication.name)"
    )
    public ResponseEntity<Topic> delete(
            @PathVariable("id") Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                topicService.delete(
                        id,
                        authentication.getName()
                )
        );
    }
}
