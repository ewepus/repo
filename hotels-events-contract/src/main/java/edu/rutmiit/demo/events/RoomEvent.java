package edu.rutmiit.demo.events;

/**
 * Семейство событий, связанных с книгами.
 *
 * Sealed interface (Java 17+) ограничивает набор наследников — компилятор гарантирует,
 * что BookEvent может быть ТОЛЬКО Created, Updated или Deleted.
 * Это делает switch/pattern matching исчерпывающим (exhaustive):
 *
 *   switch (event) {
 *       case BookEvent.Created c -> ...
 *       case BookEvent.Updated u -> ...
 *       case BookEvent.Deleted d -> ...
 *       // компилятор знает, что других вариантов нет
 *   }
 *
 * Полиморфная десериализация выполняется не через Jackson-аннотации,
 * а через поле eventType в EventMetadata — consumer определяет конкретный тип
 * по routing key и десериализует payload в нужный record напрямую.
 */
public sealed interface RoomEvent {

    /**
     * Книга создана. Содержит все ключевые атрибуты новой книги.
     */
    record Created(
            Long roomId,
            Integer seqNumber,
            Integer price,
            Integer area,
            String clientFullName
    ) implements RoomEvent {}

    /**
     * Книга обновлена. Содержит актуальное состояние после обновления.
     * В промышленных системах здесь могут быть и старые значения (before/after),
     * но для демонстрации достаточно нового состояния.
     */
    record Updated(
            Long roomId,
            Integer seqNumber,
            Integer price,
            Integer area
    ) implements RoomEvent {}

    /**
     * Книга удалена. Достаточно идентификатора — после удаления данных нет.
     */
    record Deleted(
            Long roomId,
            Integer seqNumber
    ) implements RoomEvent {}

    /**
     * Книга обогащена аналитикой — результат gRPC-вызова к analytics-серверу.
     *
     * Событие публикуется grpc-enrichment-client после получения ответа
     * от grpc-analytics-server. Содержит вычисленные метрики книги.
     */
    record Enriched(
            Long roomId,
            Integer seqNumber,
            int estimatedStayMinutes,
            double recommendationScore
    ) implements RoomEvent {}
}
