package net.tomasbot.matchday.api.controller.converter;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;
import lombok.SneakyThrows;
import net.tomasbot.matchday.model.video.PartIdentifier;
import net.tomasbot.matchday.model.video.VideoFile;
import org.jetbrains.annotations.NotNull;
import tools.jackson.core.JsonParser;
import tools.jackson.core.TreeNode;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class VideoFilesDeserializer extends ValueDeserializer<Map<PartIdentifier, VideoFile>> {

  private static @NotNull VideoFile parseVideoFile(@NotNull TreeNode subNode)
      throws MalformedURLException {
    VideoFile videoFile = new VideoFile();

    Iterator<String> fieldNames = subNode.propertyNames().stream().iterator();
    while (fieldNames.hasNext()) {
      String fieldName = fieldNames.next().trim();
      String fieldVal = subNode.get(fieldName).toString();

      if ("null".equals(fieldVal)) continue;

      String value = fieldVal.substring(1, fieldVal.length() - 1); // remove "'s
      switch (fieldName) {
        case "videoFileId" -> videoFile.setFileId(UUID.fromString(value));
        case "externalUrl" -> videoFile.setExternalUrl(new URL(value));
        case "title" -> videoFile.setTitle(PartIdentifier.from(value));
      }
    }
    return videoFile;
  }

  @SneakyThrows
  @Override
  public Map<PartIdentifier, VideoFile> deserialize(
      @NotNull JsonParser p, DeserializationContext ctxt) {
    Map<PartIdentifier, VideoFile> videoFiles = new HashMap<>();
    TreeNode node = p.readValueAsTree();

    for (String partValue : node.propertyNames()) {
      PartIdentifier part = PartIdentifier.valueOf(partValue);
      TreeNode subNode = node.get(partValue);

      VideoFile videoFile = parseVideoFile(subNode);
      videoFiles.put(part, videoFile);
    }

    return videoFiles;
  }
}
