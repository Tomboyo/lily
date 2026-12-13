package io.github.tomboyo.lily.compiler.cg;

import static io.github.tomboyo.lily.compiler.cg.AstApiCodeGen.renderAstAPi;
import static io.github.tomboyo.lily.compiler.cg.AstClassAliasCodeGen.renderAstClassAlias;
import static io.github.tomboyo.lily.compiler.cg.AstClassCodeGen.renderClass;
import static io.github.tomboyo.lily.compiler.cg.AstHeadersCodeGen.renderAstHeaders;
import static io.github.tomboyo.lily.compiler.cg.AstInterfaceCodeGen.renderAstInterface;
import static io.github.tomboyo.lily.compiler.cg.AstResponseCodeGen.renderAstResponse;
import static io.github.tomboyo.lily.compiler.cg.AstResponseSumCodeGen.renderAstResponseSum;
import static io.github.tomboyo.lily.compiler.cg.AstTaggedOperationCodeGen.renderAstTaggedOperations;

import clojure.java.api.Clojure;
import clojure.lang.IFn;
import io.github.tomboyo.lily.compiler.ast.Ast;
import io.github.tomboyo.lily.compiler.ast.AstApi;
import io.github.tomboyo.lily.compiler.ast.AstClass;
import io.github.tomboyo.lily.compiler.ast.AstClassAlias;
import io.github.tomboyo.lily.compiler.ast.AstDirectory;
import io.github.tomboyo.lily.compiler.ast.AstHeaders;
import io.github.tomboyo.lily.compiler.ast.AstInterface;
import io.github.tomboyo.lily.compiler.ast.AstOperation;
import io.github.tomboyo.lily.compiler.ast.AstOperations;
import io.github.tomboyo.lily.compiler.ast.AstResponse;
import io.github.tomboyo.lily.compiler.ast.AstResponseSum;
import io.github.tomboyo.lily.compiler.ast.AstTaggedOperations;
import io.github.tomboyo.lily.compiler.ast.AstTemplate;
import io.github.tomboyo.lily.compiler.icg.Config;

/** Generates java source code from AST */
public class CodeGen {
  public static Source renderAst(Ast ast) {
    return switch (ast) {
      case AstApi astApi -> renderAstAPi(astApi);
      case AstClass astClass -> renderClass(astClass);
      case AstClassAlias astClassAlias -> renderAstClassAlias(astClassAlias);
      // TODO: rendered headers are not currently used.
      case AstHeaders astHeaders -> renderAstHeaders(astHeaders);
      case AstInterface astInterface -> renderAstInterface(astInterface);
      case AstOperation astOperation -> {
        IFn require = Clojure.var("clojure.core", "require");
        require.invoke(Clojure.read("io.github.tomboyo.lily.compiler.cg.operations"));
        IFn render = Clojure.var("io.github.tomboyo.lily.compiler.cg.operations", "render");
        yield (Source) render.invoke(astOperation);
      }
      case AstResponseSum astResponseSum -> renderAstResponseSum(astResponseSum);
      case AstResponse astResponse -> renderAstResponse(astResponse);
      case AstTaggedOperations astTaggedOperations ->
          renderAstTaggedOperations(astTaggedOperations);
      case AstTemplate astTemplate -> {
        Config.assertIsDevMode();
        IFn require = Clojure.var("clojure.core", "require");
        require.invoke(Clojure.read("io.github.tomboyo.lily.compiler.cg.template"));
        IFn render = Clojure.var("io.github.tomboyo.lily.compiler.cg.template", "render");
        yield (Source) render.invoke(astTemplate);
      }
      case AstDirectory astDirectory -> {
        Config.assertIsDevMode();
        IFn require = Clojure.var("clojure.core", "require");
        require.invoke(Clojure.read("io.github.tomboyo.lily.compiler.cg.directory"));
        IFn render = Clojure.var("io.github.tomboyo.lily.compiler.cg.directory", "render");
        yield (Source) render.invoke(astDirectory);
      }
      case AstOperations astOperations -> {
        Config.assertIsDevMode();
        IFn require = Clojure.var("clojure.core", "require");
        require.invoke(Clojure.read("io.github.tomboyo.lily.compiler.cg.operations-v2"));
        IFn render = Clojure.var("io.github.tomboyo.lily.compiler.cg.operations-v2", "render");
        yield (Source) render.invoke(astOperations);
      }
    };
  }
}
