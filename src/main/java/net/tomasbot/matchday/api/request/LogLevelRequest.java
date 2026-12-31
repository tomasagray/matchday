package net.tomasbot.matchday.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LogLevelRequest(@NotBlank @Size(max = 25) String level) {}
