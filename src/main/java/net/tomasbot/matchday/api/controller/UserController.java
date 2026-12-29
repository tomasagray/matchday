package net.tomasbot.matchday.api.controller;

import net.tomasbot.matchday.api.resource.UserResource;
import net.tomasbot.matchday.api.resource.UserResource.UserResourceModeller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

  private final UserResourceModeller modeller;

  public UserController(UserResourceModeller modeller) {
    this.modeller = modeller;
  }

  @GetMapping("/me")
  public ResponseEntity<UserResource> getCurrentUser(Authentication auth) {
    UserResource model = modeller.toModel(auth);
    return ResponseEntity.ok().body(model);
  }
}
