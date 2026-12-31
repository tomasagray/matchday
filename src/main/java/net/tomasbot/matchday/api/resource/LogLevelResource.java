package net.tomasbot.matchday.api.resource;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import lombok.Data;
import lombok.EqualsAndHashCode;
import net.tomasbot.matchday.api.controller.admin.LogLevelController;
import net.tomasbot.matchday.api.request.LogLevelRequest;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.logging.LogLevel;
import org.springframework.hateoas.LinkRelation;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;

@Data
@EqualsAndHashCode(callSuper = true)
@Relation(collectionRelation = "log_levels")
public class LogLevelResource extends RepresentationModel<LogLevelResource> {

  private static final LinkRelation SUPPORTED = LinkRelation.of("supported");
  private static final LinkRelation SET = LinkRelation.of("set");
  private static final LinkRelation CURRENT = LinkRelation.of("current");

  private String level;

  @Component
  public static class LogLevelModeller
      extends RepresentationModelAssemblerSupport<LogLevel, LogLevelResource> {

    LogLevelModeller() {
      super(LogLevelController.class, LogLevelResource.class);
    }

    @Override
    public @NonNull LogLevelResource toModel(@NonNull LogLevel entity) {
      LogLevelResource model = instantiateModel(entity);
      String name = entity.name();

      model.setLevel(name);

      // add links
      model.add(
          linkTo(methodOn(LogLevelController.class).getSupportedLogLevels()).withRel(SUPPORTED));
      model.add(
          linkTo(methodOn(LogLevelController.class).setMatchdayLogLevel(new LogLevelRequest(name)))
              .withRel(SET));
      model.add(linkTo(methodOn(LogLevelController.class).getMatchdayLogLevel()).withRel(CURRENT));

      return model;
    }
  }
}
