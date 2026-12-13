# RFC6570 query string templates

TODO: {?%2A} should be used in query templates for query parameters named *,
      since is not permitted in RFC6570 templates as a var name.

TODO: - pipeDelimited and spaceDelimited query parameters must never be
        exploded.
      - deepObject parameters must always be exploded.
      Is there a way to assert that is true in Lily, or cover it in the tests?
