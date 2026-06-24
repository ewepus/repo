package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для обновления автора.
 * Соответствует input UpdateAuthorInput в GraphQL-схеме.
 */
public record UpdateClientInputGql(
        String firstName,
        String lastName,
        String email
) {}
