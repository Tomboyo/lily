package io.github.tomboyo.lily.http.model;

import java.util.Map;

/** Key-value pairs for path, query, header, and cookie parameters. */
public interface IParameters {
  static NoParameters none() {
    return new NoParameters();
  }

  /**
   * Convert this {@code IParameters} to a {@link Map}.
   *
   * <p>The value of each entry in the resulting map may be a primitive, a {@link java.util.List},
   * or a {@link java.util.Map}. Arrays and generic java objects are not permitted and must be
   * expressed as {@code List}s and {@code Map}s instead. This is a limitation of the underlying
   * {@link io.github.stduritemplate.StdUriTemplate} library.
   */
  Map<String, Object> asMap();
}
