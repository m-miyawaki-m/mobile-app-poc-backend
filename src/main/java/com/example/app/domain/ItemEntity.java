package com.example.app.domain;

import java.time.OffsetDateTime;

public record ItemEntity(
    String id,
    String name,
    Integer quantity,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) { }
