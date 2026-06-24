package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.hotelsapicontract.dto.RoomRequest;
import edu.rutmiit.demo.hotelsapicontract.dto.RoomResponse;
import edu.rutmiit.demo.hotelsapicontract.dto.PagedResponse;
import edu.rutmiit.demo.hotelsapicontract.dto.UpdateRoomRequest;
import edu.rutmiit.demo.demorest.graphql.types.RoomConnectionGql;
import edu.rutmiit.demo.demorest.graphql.types.RoomFilterGql;
import edu.rutmiit.demo.demorest.graphql.types.CreateRoomInputGql;
import edu.rutmiit.demo.demorest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.demorest.graphql.types.UpdateRoomInputGql;
import edu.rutmiit.demo.demorest.service.RoomService;

/**
 * DataFetcher для операций с книгами.
 * <p>
 * Аннотация @DgsComponent регистрирует этот класс как компонент DGS-фреймворка.
 * Каждый метод с @DgsQuery или @DgsMutation привязывается к соответствующему полю
 * в GraphQL-схеме. DGS находит их по имени метода (или по явному параметру field).
 * <p>
 * Этот DataFetcher обрабатывает корневые поля Query и Mutation для книг.
 * Вложенные поля (Book.author) обрабатываются в отдельном резолвере.
 */
@DgsComponent
public class RoomDataFetcher {

    private final RoomService roomService;

    public RoomDataFetcher(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * Получение книги по идентификатору.
     * Соответствует полю Query.book(id: ID!) в схеме.
     * Возвращает null если книга не найдена (вместо исключения, как принято в GraphQL).
     */
    @DgsQuery
    public RoomResponse room(@InputArgument String id) {
        return roomService.findRoomById(Long.parseLong(id));
    }

    /**
     * Список книг с фильтрацией и пагинацией.
     * Соответствует полю Query.books(filter, page, size) в схеме.
     *
     * @InputArgument автоматически маппит GraphQL-аргументы на Java-параметры.
     * Для сложных типов (input BookFilter) DGS сам десериализует JSON в объект.
     */
    @DgsQuery
    public RoomConnectionGql rooms(
            @InputArgument RoomFilterGql filter,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        // Подставляем значения по умолчанию, если клиент не передал аргументы
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        // Извлекаем параметры фильтрации
        Long clientId = null;
        Integer seqNumber = null;
        Integer price = null;
        Integer area = null;

        if (filter != null) {
            clientId = filter.clientId() != null ? filter.clientId() : null;
            seqNumber = filter.seqNumber();
            price = filter.price();
            area = filter.area();
        }

        // Переиспользуем существующий сервисный слой — GraphQL не дублирует бизнес-логику
        PagedResponse<RoomResponse> paged = roomService.findAllRooms(
                clientId, seqNumber, price, area, pageNum, pageSize);

        return new RoomConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }

    /**
     * Создание книги.
     * Соответствует полю Mutation.createBook(input: CreateBookInput!) в схеме.
     */
    @DgsMutation
    public RoomResponse createRoom(@InputArgument CreateRoomInputGql input) {
        RoomRequest request = new RoomRequest(
                input.clientId(),
                input.seqNumber(),
                input.price(),
                input.area()
        );
        return roomService.createRoom(request);
    }

    /**
     * Обновление книги.
     * Соответствует полю Mutation.updateBook(id, input) в схеме.
     */
    @DgsMutation
    public RoomResponse updateRoom(@InputArgument String id, @InputArgument UpdateRoomInputGql input) {
        UpdateRoomRequest request = new UpdateRoomRequest(
                input.seqNumber(),
                input.price(),
                input.area()
        );
        return roomService.updateRoom(Long.parseLong(id), request);
    }

    /**
     * Удаление книги.
     * Соответствует полю Mutation.deleteBook(id) в схеме.
     * Возвращает true при успешном удалении.
     */
    @DgsMutation
    public boolean deleteRoom(@InputArgument String id) {
        roomService.deleteRoom(Long.parseLong(id));
        return true;
    }
}
