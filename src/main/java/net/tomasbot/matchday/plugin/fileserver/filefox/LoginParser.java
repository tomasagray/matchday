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

package net.tomasbot.matchday.plugin.fileserver.filefox;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import net.tomasbot.matchday.common.HttpConnectionManager;
import net.tomasbot.matchday.model.FileServerUser;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.ClientResponse;

@Data
@Component
public class LoginParser {

  private final HttpConnectionManager connectionManager;
  private final PageEvaluator pageEvaluator;
  private final FileFoxPluginProperties pluginProperties;
  private final URI loginUri;

  public LoginParser(
      HttpConnectionManager connectionManager,
      PageEvaluator pageEvaluator,
      @NotNull FileFoxPluginProperties pluginProperties)
      throws URISyntaxException {
    this.connectionManager = connectionManager;
    this.pageEvaluator = pageEvaluator;
    this.pluginProperties = pluginProperties;
    this.loginUri = pluginProperties.getLoginUrl().toURI();
  }

  public ClientResponse performLogin(@NotNull final FileServerUser user) {
    final Map<String, String> loginData = getLoginData(user);
    final MultiValueMap<String, String> emptyCookies = new LinkedMultiValueMap<>();
    ClientResponse loginResponse = connectionManager.post(loginUri, emptyCookies, loginData);
    return evaluateLoginResponse(loginResponse);
  }

  private @NotNull ClientResponse evaluateLoginResponse(
      @NotNull final ClientResponse loginResponse) {
    HttpStatusCode statusCode = loginResponse.statusCode();
    String body = loginResponse.bodyToMono(String.class).block();
    FileFoxPage page = pageEvaluator.getFileFoxPage(body);

    if (!(page instanceof FileFoxPage.Profile)) {
      return loginResponse
          .mutate()
          .statusCode(HttpStatus.UNAUTHORIZED)
          .body(page.getText())
          .build();
    }
    if (statusCode.is3xxRedirection()) {
      // Correct status code
      return loginResponse.mutate().statusCode(HttpStatus.OK).body(page.getText()).build();
    }
    return loginResponse;
  }

  @NotNull
  private Map<String, String> getLoginData(@NotNull FileServerUser user) {
    final String email = URLEncoder.encode(user.getUsername(), StandardCharsets.UTF_8);
    final String password = URLEncoder.encode(user.getPassword(), StandardCharsets.UTF_8);

    final Map<String, String> loginData = new LinkedHashMap<>();
    loginData.put("email", email);
    loginData.put("password", password);
    loginData.put("op", "login");
    loginData.put("redirect", "");
    loginData.put("rand", "");
    return loginData;
  }
}
