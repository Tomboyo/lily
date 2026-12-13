package io.github.tomboyo.lily.compiler.icg;

import static java.util.function.Function.identity;
import static org.slf4j.LoggerFactory.getLogger;

import io.github.tomboyo.lily.compiler.ast.Ast;
import io.github.tomboyo.lily.compiler.ast.AstDirectory;
import io.github.tomboyo.lily.compiler.ast.AstOperations;
import io.github.tomboyo.lily.compiler.ast.AstTemplate;
import io.github.tomboyo.lily.compiler.ast.Fqn;
import io.github.tomboyo.lily.compiler.ast.PackageName;
import io.github.tomboyo.lily.compiler.ast.ParameterLocation;
import io.github.tomboyo.lily.compiler.ast.SimpleName;
import io.github.tomboyo.lily.compiler.oas.model.Components;
import io.github.tomboyo.lily.compiler.oas.model.OpenApi;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.slf4j.Logger;

public class AstGenerator {

  private static final Logger LOGGER = getLogger(AstGenerator.class);

  private final PackageName basePackage;

  private AstGenerator(PackageName basePackage) {
    this.basePackage = basePackage;
  }

  public static Stream<Ast> evaluate(PackageName basePackage, OpenApi openApi) {
    return new AstGenerator(basePackage).evaluate(openApi);
  }

  private Stream<Ast> evaluate(OpenApi openApi) {
    return Stream.of(evaluateComponents(openApi), evaluatePaths(openApi)).flatMap(identity());
  }

  private Stream<Ast> evaluateComponents(OpenApi openApi) {
    return openApi.components().map(Components::schemas).orElse(Map.of()).entrySet().stream()
        .filter(
            entry -> {
              if (entry.getValue().isEmpty()) {
                LOGGER.warn("#/components/schemas/{} has no schema.", entry.getKey());
              }
              return entry.getValue().isPresent();
            })
        .flatMap(
            entry ->
                OasComponentsToAst.evaluate(
                    basePackage, SimpleName.of(entry.getKey()), entry.getValue().get()));
  }

  private Stream<Ast> evaluatePaths(OpenApi openApi) {
    var evaluatedPathItems =
        openApi.paths().entrySet().stream()
            .flatMap(
                entry -> {
                  var relativePath = entry.getKey();
                  var pathItem = entry.getValue();
                  return OasPathsToAst.evaluatePathItem(basePackage, relativePath, pathItem);
                })
            .collect(Collectors.toSet());
    var taggedOperations =
        OasPathsToAst.evaluateTaggedOperations(basePackage, evaluatedPathItems)
            .collect(Collectors.toSet());
    var api = OasPathsToAst.evaluateApi(basePackage, taggedOperations);

    Stream<Ast> s =
        Stream.of(
                evaluatedPathItems.stream()
                    .flatMap(result -> result.ast().stream()), // AST for parameter schemas,
                evaluatedPathItems.stream()
                    .map(result -> result.operation()), // Ast for operation builders,
                taggedOperations.stream(), // ast for tag groups,
                Stream.of(api)) // and ast for the API root.
            .flatMap(identity());

    if (Config.isDevMode()) {
      var templates =
          evaluatedPathItems.stream()
              .map(OasOperationToAst.TagsOperationAndAst::operation)
              .map(
                  operation ->
                      new AstTemplate(
                          Fqn.newBuilder(
                                  basePackage.resolve("templates"), operation.operationName())
                              .build(),
                          operation.parameters().stream()
                              .filter(p -> ParameterLocation.PATH == p.location())
                              .toList()))
              .collect(Collectors.toSet());
      var directory =
          new AstDirectory(
              Fqn.newBuilder(basePackage, SimpleName.of("Directory")).build(), templates);

      s = Stream.concat(s, Stream.<Ast>concat(templates.stream(), Stream.of(directory)));

      var astOperations =
          new AstOperations(
              Fqn.newBuilder(basePackage, SimpleName.of("Operations")).build(),
              evaluatedPathItems.stream()
                  .map(OasOperationToAst.TagsOperationAndAst::operation)
                  .collect(Collectors.toSet()));

      s = Stream.concat(s, Stream.of(astOperations));
    }

    return s;
  }
}
