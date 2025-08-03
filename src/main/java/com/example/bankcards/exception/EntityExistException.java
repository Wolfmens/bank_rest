package com.example.bankcards.exception;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class EntityExistException extends RuntimeException {

    private final Object obj;

    public EntityExistException(@NotNull String s, Object o) {
        super(s);
        this.obj = o;
    }
}
