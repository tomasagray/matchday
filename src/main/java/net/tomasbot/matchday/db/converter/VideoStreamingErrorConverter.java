package net.tomasbot.matchday.db.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.lang.reflect.Type;
import net.tomasbot.matchday.common.JsonParser;
import net.tomasbot.matchday.model.video.VideoStreamingError;
import tools.jackson.core.type.TypeReference;

@Converter
public class VideoStreamingErrorConverter
    implements AttributeConverter<VideoStreamingError, String> {

  private static final Type type = new TypeReference<VideoStreamingError>() {}.getType();

  @Override
  public String convertToDatabaseColumn(VideoStreamingError attribute) {
    return JsonParser.toJson(attribute, type);
  }

  @Override
  public VideoStreamingError convertToEntityAttribute(String dbData) {
    return JsonParser.fromJson(dbData, type);
  }
}
