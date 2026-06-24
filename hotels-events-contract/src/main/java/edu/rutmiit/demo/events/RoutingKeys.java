package edu.rutmiit.demo.events;

/**
 * Константы для маршрутизации событий в RabbitMQ.
 * <p>
 * Routing key в topic exchange работает как почтовый индекс:
 * - "book.created" — конкретное событие
 * - "book.*"       — все события книг
 * - "#"            — все события вообще
 * <p>
 * Вынесены в контракт, чтобы publisher и consumer использовали одни и те же строки.
 * Рассогласование routing key — частая ошибка, которую трудно отследить.
 */
public final class RoutingKeys {

    private RoutingKeys() {
        // утилитарный класс — экземпляры не создаём
    }

    // Имя общего topic exchange для доменных событий
    public static final String EXCHANGE = "hotels.events";

    // Routing keys для событий книг
    public static final String ROOM_CREATED = "room.created";
    public static final String ROOM_UPDATED = "room.updated";
    public static final String ROOM_DELETED = "room.deleted";
    public static final String ROOM_ENRICHED = "room.enriched";

    // Routing keys для событий авторов
    public static final String CLIENT_CREATED = "client.created";
    public static final String CLIENT_DELETED = "client.deleted";

    // Паттерны для подписки (wildcard)
    public static final String ALL_ROOM_EVENTS = "room.*";
    public static final String ALL_CLIENT_EVENTS = "client.*";
    public static final String ALL_EVENTS = "#";
}
