package net.tomasbot.matchday.api.resource;

import java.util.ArrayList;
import java.util.Collection;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.tomasbot.matchday.api.controller.UserController;
import org.jspecify.annotations.NonNull;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserResource extends RepresentationModel<UserResource> {

  private String name;
  private final Collection<String> roles = new ArrayList<>();

  @Component
  public static class UserResourceModeller
      extends RepresentationModelAssemblerSupport<Authentication, UserResource> {

    public UserResourceModeller() {
      super(UserController.class, UserResource.class);
    }

    @Override
    public @NonNull UserResource toModel(@NonNull Authentication auth) {
      UserResource model = instantiateModel(auth);

      model.setName(auth.getName());

      // Roles
      auth.getAuthorities().stream()
          .map(GrantedAuthority::getAuthority)
          .forEach(model.getRoles()::add);

      return model;
    }
  }
}
