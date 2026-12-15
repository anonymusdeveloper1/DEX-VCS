package core;

public record Branch(
        String name,
        String commitHash,
        String createdAt
) {
}
