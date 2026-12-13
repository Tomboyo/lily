package io.github.tomboyo.lily.http.model;

import static java.util.Objects.requireNonNull;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

public record QueryTemplate(String rfc6570template, Map<String, Style> styles) {
  public enum Style {
    DEEP_OBJECT("deepObject"),
    PIPE_DELIMITED("pipeDelimited"),
    SPACE_DELIMITED("spaceDelimited");

    final String openApiStyle;

    Style(String openApiStyle) {
      this.openApiStyle = openApiStyle;
    }

    public static Optional<Style> fromString(String string) {
      requireNonNull(string);
      return Arrays.stream(values())
          .filter(style -> style.openApiStyle.equalsIgnoreCase(string))
          .findFirst();
    }
  }
}
