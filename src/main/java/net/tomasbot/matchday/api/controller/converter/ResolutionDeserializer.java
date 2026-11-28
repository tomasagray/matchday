package net.tomasbot.matchday.api.controller.converter;

import net.tomasbot.matchday.model.video.Resolution;
import org.jetbrains.annotations.NotNull;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class ResolutionDeserializer extends ValueDeserializer<Resolution> {

  @Override
  public Resolution deserialize(@NotNull JsonParser parser, DeserializationContext context) {
    final String str = parser.getValueAsString();
    return Resolution.fromString(str);
  }
}
