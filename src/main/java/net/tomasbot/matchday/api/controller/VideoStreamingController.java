/*
 * Copyright (c) 2022.
 *
 * This file is part of Matchday.
 *
 * Matchday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Matchday is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Matchday.  If not, see <http://www.gnu.org/licenses/>.
 */

package net.tomasbot.matchday.api.controller;

import java.io.IOException;
import java.util.UUID;
import net.tomasbot.matchday.api.resource.VideoFileSourceResource;
import net.tomasbot.matchday.api.resource.VideoPlaylistResource;
import net.tomasbot.matchday.api.service.EventService;
import net.tomasbot.matchday.api.service.video.VideoSegmentIdValidator;
import net.tomasbot.matchday.api.service.video.VideoStreamingService;
import net.tomasbot.matchday.model.Event;
import net.tomasbot.matchday.model.video.VideoFileSource;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.io.Resource;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/video")
public class VideoStreamingController {

  public static final String MEDIA_TYPE_APPLE_MPEGURL = "application/vnd.apple.mpegurl";

  private final VideoFileSourceResource.VideoSourceModeller videoSourceAssembler;
  private final VideoPlaylistResource.VideoPlaylistResourceAssembler playlistAssembler;
  private final VideoStreamingService streamingService;
  private final EventService eventService;
  private final VideoSegmentIdValidator segmentIdValidator;

  public VideoStreamingController(
      VideoFileSourceResource.VideoSourceModeller videoSourceAssembler,
      VideoPlaylistResource.VideoPlaylistResourceAssembler playlistAssembler,
      VideoStreamingService streamingService,
      EventService eventService,
      VideoSegmentIdValidator segmentIdValidator) {
    this.videoSourceAssembler = videoSourceAssembler;
    this.playlistAssembler = playlistAssembler;
    this.streamingService = streamingService;
    this.eventService = eventService;
    this.segmentIdValidator = segmentIdValidator;
  }

  @NotNull
  private static RuntimeException getPlaylistError(UUID fileSrcId) {
    final String msg = "Could not create playlist for VideoFileSource: " + fileSrcId;
    return new IllegalArgumentException(msg);
  }

  @RequestMapping(
      value = {"/event/{eventId}/video-sources"},
      method = RequestMethod.GET)
  public ResponseEntity<CollectionModel<VideoFileSourceResource>> getVideoResources(
      @PathVariable UUID eventId) {
    return eventService
        .fetchById(eventId)
        .map(Event::getFileSources)
        .map(sources -> videoSourceAssembler.toCollectionModel(eventId, sources))
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @RequestMapping(
      value = "/event/{eventId}/playlist/preferred",
      method = RequestMethod.GET,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<VideoPlaylistResource> getPreferredPlaylist(@PathVariable UUID eventId) {
    return eventService
        .fetchById(eventId)
        .flatMap(streamingService::getBestVideoStreamPlaylist)
        .map(playlistAssembler::toModel)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @RequestMapping(
      value = "/stream/{fileSrcId}/playlist",
      method = RequestMethod.GET,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<VideoPlaylistResource> getVideoStreamPlaylist(
      @PathVariable("fileSrcId") UUID fileSrcId) {
    return streamingService
        .beginStreamingVideo(fileSrcId)
        .map(playlistAssembler::toModel)
        .map(ResponseEntity::ok)
        .orElseThrow(() -> getPlaylistError(fileSrcId));
  }

  @RequestMapping(
      value = "/part/{partId}/playlist.m3u8",
      method = RequestMethod.GET,
      produces = MEDIA_TYPE_APPLE_MPEGURL)
  public ResponseEntity<String> getVideoPartPlaylist(@PathVariable("partId") Long partId)
      throws Exception {
    String playlistFile = streamingService.readPlaylistFile(partId);
    return ResponseEntity.ok(playlistFile);
  }

  @RequestMapping(
      value = "/part/{partId}/{segmentId}.ts",
      method = RequestMethod.GET,
      produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public ResponseEntity<Resource> getSegmentFile(
      @PathVariable("partId") Long partId, @PathVariable("segmentId") String segmentId) {
    // ensure raw data from the world is not passed to server
    String validatedSegmentId = segmentIdValidator.validateSegmentId(segmentId);

    Resource videoSegmentResource =
        streamingService.getVideoSegmentResource(partId, validatedSegmentId);
    return videoSegmentResource != null
        ? ResponseEntity.ok(videoSegmentResource)
        : ResponseEntity.notFound().build();
  }

  @RequestMapping(
      value = "/stream/{fileSrcId}/{videoFileId}/download",
      method = RequestMethod.POST,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> downloadVideoStream(
      @PathVariable("fileSrcId") UUID fileSrcId, @PathVariable("videoFileId") UUID videoFileID) {
    return streamingService
        .downloadVideoStream(fileSrcId, videoFileID)
        .map(playlistAssembler::toModel)
        .map(ResponseEntity::ok)
        .orElseThrow(() -> getPlaylistError(fileSrcId));
  }

  @RequestMapping(
      value = "/stream/{fileSrcId}/kill-streams",
      method = RequestMethod.POST,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Integer> killStreamTasks(@PathVariable("fileSrcId") UUID fileSrcId) {
    return ResponseEntity.ok(streamingService.killAllStreamsFor(fileSrcId));
  }

  @RequestMapping(
      value = "/stream/{videoFileId}/kill-stream",
      method = RequestMethod.POST,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<UUID> killStream(@PathVariable("videoFileId") UUID videoFileId) {
    streamingService.killStreamFor(videoFileId);
    return ResponseEntity.ok(videoFileId);
  }

  @RequestMapping(
      value = "/stream",
      method = RequestMethod.PATCH,
      produces = MediaType.APPLICATION_JSON_VALUE,
      consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<VideoFileSourceResource> updateVideoStream(
      @RequestBody VideoFileSourceResource resource) {
    VideoFileSource source = videoSourceAssembler.fromModel(resource);
    VideoFileSource updated = streamingService.updateVideoFileSource(source);
    VideoFileSourceResource model = videoSourceAssembler.toModel(updated);
    return ResponseEntity.ok(model);
  }

  @RequestMapping(value = "/stream/{fileSrcId}", method = RequestMethod.DELETE)
  public ResponseEntity<?> deleteVideoSource(@PathVariable UUID fileSrcId) throws IOException {
    streamingService.deleteVideoFileSource(fileSrcId);
    return ResponseEntity.ok().build();
  }

  @RequestMapping(
      value = "/stream/{videoFileId}/stream",
      method = RequestMethod.DELETE,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<UUID> deleteStream(@PathVariable("videoFileId") UUID videoFileId)
      throws IOException {
    streamingService.deleteVideoData(videoFileId);
    return ResponseEntity.ok(videoFileId);
  }

  @RequestMapping(
      value = "/stream/{fileSrcId}/streams",
      method = RequestMethod.DELETE,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<UUID> deleteVideoData(@PathVariable("fileSrcId") UUID fileSrcId)
      throws IOException {
    streamingService.deleteAllVideoData(fileSrcId);
    return ResponseEntity.ok(fileSrcId);
  }
}
