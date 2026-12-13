package io.github.tomboyo.lily.compiler.ast;

import java.util.Set;

public record AstOperations(Fqn name, Set<AstOperation> operations) implements Ast {}
