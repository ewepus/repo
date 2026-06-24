package edu.rutmiit.demo.events;

/**
 * Семейство событий, связанных с авторами.
 *
 * Аналогично BookEvent — sealed interface гарантирует полный перечень вариантов.
 * Десериализация по eventType, а не через Jackson-аннотации.
 */
public sealed interface ClientEvent {

    /**
     * Автор создан. Содержит основные атрибуты нового автора.
     */
    record Created(
            Long clientId,
            String firstName,
            String lastName,
            String fullName,
            String email
    ) implements ClientEvent {}

    /**
     * Автор удалён. В нашей системе удаление каскадное — вместе с книгами.
     */
    record Deleted(
            Long clientId,
            String fullName,
            int deletedRoomsCount
    ) implements ClientEvent {}
}
