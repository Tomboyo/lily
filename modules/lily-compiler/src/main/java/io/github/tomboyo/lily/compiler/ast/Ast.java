package io.github.tomboyo.lily.compiler.ast;

/** Ast (Abstract Syntax Tree) elements define new Java types. */
public sealed interface Ast
    permits AstApi,
        AstClass,
        AstClassAlias,
        AstDirectory,
        AstHeaders,
        AstInterface,
        AstOperation,
        AstOperations,
        AstResponse,
        AstResponseSum,
        AstTaggedOperations,
        AstTemplate {
  Fqn name();
}
