package com.labguard.identity.domain;

public record User(Long id, String username, String passwordHash, String role) {}
