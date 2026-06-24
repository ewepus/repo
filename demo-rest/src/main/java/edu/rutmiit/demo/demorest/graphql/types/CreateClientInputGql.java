package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для создания автора.
 * Соответствует input CreateAuthorInput в GraphQL-схеме.
 */
public record CreateClientInputGql(
        String firstName,
        String lastName,
        String email
) {}
