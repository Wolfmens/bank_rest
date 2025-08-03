package com.example.bankcards.security;

import java.util.UUID;

public interface UserDetailsCustom {

    String getEmail();

    UUID getId();

    boolean isBlocked();


}
