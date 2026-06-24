package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.hotelsapicontract.dto.ClientResponse;
import edu.rutmiit.demo.hotelsapicontract.dto.RoomResponse;
import edu.rutmiit.demo.hotelsapicontract.dto.PagedResponse;
import edu.rutmiit.demo.demorest.graphql.types.RoomConnectionGql;
import edu.rutmiit.demo.demorest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.demorest.service.RoomService;

/**
 * Вложенный резолвер для поля Author.books.
 * <p>
 * Срабатывает когда клиент запрашивает книги автора:
 * <p>
 * query {
 * author(id: "1") {
 * fullName
 * books(page: 0, size: 5) {    ← этот резолвер
 * content {
 * title
 * }
 * totalElements
 * }
 * }
 * }
 * <p>
 * Демонстрирует работу с аргументами вложенного поля (page, size)
 * и доступ к родительскому объекту (Author).
 */
@DgsComponent
public class ClientRoomsDataFetcher {

    private final RoomService roomService;

    public ClientRoomsDataFetcher(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * Загружает книги указанного автора с пагинацией.
     * <p>
     * Аргументы (page, size) берутся из GraphQL-запроса через @InputArgument.
     * Родительский объект (Author) берётся из DgsDataFetchingEnvironment.
     */
    @DgsData(parentType = "Client", field = "rooms")
    public RoomConnectionGql rooms(
            DgsDataFetchingEnvironment dfe,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        ClientResponse client = dfe.getSource();

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        // Фильтруем книги по ID автора — переиспользуем сервис
        PagedResponse<RoomResponse> paged = roomService.findAllRooms(
                client.getId(), null, null, null, pageNum, pageSize);

        return new RoomConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }
}
