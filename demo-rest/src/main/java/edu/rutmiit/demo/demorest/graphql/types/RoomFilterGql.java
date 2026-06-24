package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для фильтрации книг.
 * Соответствует input BookFilter в GraphQL-схеме.
 *
 * Все поля необязательны — клиент передаёт только нужные фильтры.
 */
public record RoomFilterGql(
        Long clientId,
        Integer seqNumber,
        Integer price,
        Integer area
) {}
