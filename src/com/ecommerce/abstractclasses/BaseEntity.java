package com.ecommerce.abstractclasses;

import java.time.Instant;

public abstract class BaseEntity {
    protected String id;
    protected Instant createdAt;

    public BaseEntity() {
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    protected void setId(String id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
