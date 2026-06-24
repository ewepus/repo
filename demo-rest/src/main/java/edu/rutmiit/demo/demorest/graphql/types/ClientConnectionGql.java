package edu.rutmiit.demo.demorest.graphql.types;

import edu.rutmiit.demo.hotelsapicontract.dto.ClientResponse;

import java.util.List;

/**
 * Тип-обёртка для постраничного ответа со списком авторов.
 * Соответствует типу AuthorConnection в GraphQL-схеме.
 */
public record ClientConnectionGql(
        List<ClientResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}
