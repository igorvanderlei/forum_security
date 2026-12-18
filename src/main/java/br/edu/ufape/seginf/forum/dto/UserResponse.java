package br.edu.ufape.seginf.forum.dto;

import br.edu.ufape.seginf.forum.model.Role;

import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String email,
        Set<Role> roles
) {
}
