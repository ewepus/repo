package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import edu.rutmiit.demo.hotelsapicontract.dto.ClientResponse;
import edu.rutmiit.demo.hotelsapicontract.dto.RoomResponse;
import edu.rutmiit.demo.demorest.service.ClientService;

/**
 * Вложенный резолвер для поля Book.author.
 * <p>
 * В GraphQL каждое поле может иметь свой резолвер. Когда клиент запрашивает
 * книгу вместе с автором:
 * <p>
 * query {
 * book(id: "1") {
 * title
 * author {       ← этот резолвер срабатывает
 * fullName
 * }
 * }
 * }
 * <p>
 * DGS вызывает этот метод для каждой книги, передавая родительский объект
 * через DgsDataFetchingEnvironment. Если клиент НЕ запросил поле author,
 * этот резолвер вообще не вызывается — экономия ресурсов.
 * <p>
 * Аннотация @DgsData(parentType, field) привязывает метод к конкретному полю
 * конкретного типа в GraphQL-схеме.
 */
@DgsComponent
public class RoomClientDataFetcher {

    private final ClientService clientService;

    public RoomClientDataFetcher(ClientService clientService) {
        this.clientService = clientService;
    }

    /**
     * Загружает автора для заданной книги.
     * <p>
     * Родительский объект (Book) извлекается из DgsDataFetchingEnvironment.
     * В нашем in-memory хранилище автор уже вложен в BookResponse,
     * поэтому мы просто его возвращаем. В реальном проекте здесь был бы
     * вызов к базе данных или внешнему сервису.
     */
    @DgsData(parentType = "Room", field = "client")
    public ClientResponse client(DgsDataFetchingEnvironment dfe) {
        RoomResponse room = dfe.getSource();

        // Если автор уже вложен в BookResponse, возвращаем его напрямую.
        // В реальном приложении здесь мог бы быть вызов authorService.findById().
        if (room.getClient() != null) {
            return room.getClient();
        }

        // Запасной вариант — загрузить автора отдельно (для демонстрации)
        return null;
    }
}
