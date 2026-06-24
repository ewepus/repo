package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для обновления книги.
 * Соответствует input UpdateBookInput в GraphQL-схеме.
 * Автора изменить нельзя.
 */
public record UpdateRoomInputGql(
        Integer seqNumber,
        Integer price,
        Integer area
) {
}
