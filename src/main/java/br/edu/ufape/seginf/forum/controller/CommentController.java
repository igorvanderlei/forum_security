package br.edu.ufape.seginf.forum.controller;

import br.edu.ufape.seginf.forum.dto.CreateCommentRequest;
import br.edu.ufape.seginf.forum.dto.UpdateCommentRequest;
import br.edu.ufape.seginf.forum.model.Comment;
import br.edu.ufape.seginf.forum.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/topics/{topicId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public ResponseEntity<List<Comment>> findByTopic(
            @PathVariable("topicId") Long topicId
    ) {
        return ResponseEntity.ok(
                commentService.findByTopic(topicId)
        );
    }

    @PostMapping
    public ResponseEntity<Comment> create(
            @PathVariable("topicId") Long topicId,
            @Valid @RequestBody CreateCommentRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                commentService.create(
                        topicId,
                        request,
                        authentication.getName()
                )
        );
    }

    @PutMapping("/{commentId}")
    @PreAuthorize(
            "hasRole('MODERATOR') or " +
                    "@commentSecurity.isOwner(#p1, authentication.name)"
    )
    public ResponseEntity<Comment> update(
            @PathVariable("topicId") Long topicId,
            @PathVariable("commentId") Long commentId,
            @Valid @RequestBody UpdateCommentRequest request
    ) {
        return ResponseEntity.ok(
                commentService.update(commentId, request)
        );
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize(
            "hasRole('MODERATOR') or " +
                    "@commentSecurity.isOwner(#p1, authentication.name)"
    )
    public ResponseEntity<Comment> delete(
            @PathVariable("topicId") Long topicId,
            @PathVariable("commentId") Long commentId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                commentService.delete(
                        commentId,
                        authentication.getName()
                )
        );
    }
}
