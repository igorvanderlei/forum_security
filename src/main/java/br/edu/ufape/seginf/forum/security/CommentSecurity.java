package br.edu.ufape.seginf.forum.security;

import br.edu.ufape.seginf.forum.model.Comment;
import br.edu.ufape.seginf.forum.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentSecurity {

    private final CommentRepository commentRepository;

    public boolean isOwner(Long commentId, String username) {

        Comment comment = commentRepository.findById(commentId)
                .orElse(null);

        if (comment == null) {
            return false;
        }

        if (comment.getDeletedAt() != null) {
            return false;
        }

        return comment.getAuthor()
                .getUsername()
                .equals(username);
    }
}
