package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.hotelsapicontract.dto.ClientRequest;
import edu.rutmiit.demo.hotelsapicontract.dto.ClientResponse;
import edu.rutmiit.demo.hotelsapicontract.dto.PagedResponse;
import edu.rutmiit.demo.demorest.graphql.types.ClientConnectionGql;
import edu.rutmiit.demo.demorest.graphql.types.CreateClientInputGql;
import edu.rutmiit.demo.demorest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.demorest.graphql.types.UpdateClientInputGql;
import edu.rutmiit.demo.demorest.service.ClientService;

/**
 * DataFetcher для операций с авторами.
 *
 * Обрабатывает корневые поля Query и Mutation, связанные с авторами.
 * Вложенные поля (Author.books) обрабатываются в AuthorBooksDataFetcher.
 *
 * Принцип разделения: один DataFetcher — одна группа связанных операций.
 * Это делает код более читаемым и тестируемым.
 */
@DgsComponent
public class ClientDataFetcher {

    private final ClientService clientService;

    public ClientDataFetcher(ClientService clientService) {
        this.clientService = clientService;
    }

    /**
     * Получение автора по идентификатору.
     * Соответствует полю Query.author(id: ID!) в схеме.
     */
    @DgsQuery
    public ClientResponse client(@InputArgument String id) {
        return clientService.findById(Long.parseLong(id));
    }

    /**
     * Список авторов с пагинацией.
     * Соответствует полю Query.authors(page, size) в схеме.
     */
    @DgsQuery
    public ClientConnectionGql clients(
            @InputArgument Integer page,
            @InputArgument Integer size) {

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        PagedResponse<ClientResponse> paged = clientService.findAll(pageNum, pageSize);

        return new ClientConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }

    /**
     * Создание автора.
     * Соответствует полю Mutation.createAuthor(input) в схеме.
     */
    @DgsMutation
    public ClientResponse createClient(@InputArgument CreateClientInputGql input) {
        ClientRequest request = new ClientRequest(
                input.firstName(),
                input.lastName(),
                input.email()
        );
        return clientService.create(request);
    }

    /**
     * Обновление автора.
     * Соответствует полю Mutation.updateAuthor(id, input) в схеме.
     */
    @DgsMutation
    public ClientResponse updateClient(@InputArgument String id, @InputArgument UpdateClientInputGql input) {
        ClientRequest request = new ClientRequest(
                input.firstName(),
                input.lastName(),
                input.email()
        );
        return clientService.update(Long.parseLong(id), request);
    }

    /**
     * Удаление автора и всех его книг (каскадно).
     * Соответствует полю Mutation.deleteAuthor(id) в схеме.
     */
    @DgsMutation
    public boolean deleteClient(@InputArgument String id) {
        clientService.delete(Long.parseLong(id));
        return true;
    }
}
