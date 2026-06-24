package edu.rutmiit.demo.grpcanalytics.service;

import edu.rutmiit.demo.grpc.AnalyzeRoomRequest;
import edu.rutmiit.demo.grpc.RoomAnalysisResponse;
import edu.rutmiit.demo.grpc.RoomAnalyticsGrpc;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Реализация gRPC-сервиса BookAnalytics.
 * <p>
 * Наследует сгенерированный базовый класс BookAnalyticsImplBase —
 * аналог того, как REST-контроллер реализует интерфейс контракта:
 * <p>
 * REST:    AuthorController implements AuthorApi
 * GraphQL: BookDataFetcher с @DgsQuery
 * gRPC:    BookAnalyticsServiceImpl extends BookAnalyticsGrpc.BookAnalyticsImplBase
 * <p>
 * Ключевые отличия от REST/GraphQL:
 * - Бинарный протокол (protobuf) вместо JSON — компактнее и быстрее
 * - Строго типизированный контракт (.proto) — несовместимость обнаруживается при компиляции
 * - HTTP/2 с мультиплексированием — несколько запросов в одном TCP-соединении
 * - Поддержка streaming (server, client, bidirectional) — здесь используем unary (простой запрос-ответ)
 */
public class RoomAnalyticsServiceImpl extends RoomAnalyticsGrpc.RoomAnalyticsImplBase {

    private static final Logger log = LoggerFactory.getLogger(RoomAnalyticsServiceImpl.class);

    /**
     * Обрабатывает запрос на анализ книги.
     * <p>
     * Паттерн gRPC: метод получает request и StreamObserver для ответа.
     * StreamObserver — это callback-интерфейс:
     * - onNext(response) — отправить ответ (для unary RPC вызывается один раз)
     * - onCompleted()    — завершить RPC
     * - onError(t)       — сообщить об ошибке
     * <p>
     * Для unary RPC (один запрос → один ответ) всегда:
     * responseObserver.onNext(response);
     * responseObserver.onCompleted();
     */
    @Override
    public void analyzeRoom(AnalyzeRoomRequest request,
                            StreamObserver<RoomAnalysisResponse> responseObserver) {

        log.info("gRPC запрос: анализ комнаты id={} «{}» (цена: {}, площадь: {})",
                request.getRoomId(), request.getSeqNumber(),
                request.getPrice(), request.getArea());

        // ─── Вычисление метрик (демонстрационная логика) ─────────────
        int stayMinutes = estimateStayTime(request.getPrice(), request.getArea());
        double score = calculateRecommendationScore(request.getPrice(), request.getArea());

        // ─── Формируем ответ ─────────────────────────────────────────
        RoomAnalysisResponse response = RoomAnalysisResponse.newBuilder()
                .setRoomId(request.getRoomId())
                .setEstimatedStayMinutes(stayMinutes)
                .setRecommendationScore(score)
                .build();

        log.info("gRPC ответ: комната id={}, время посещения={}мин, балл={}",
                response.getRoomId(), stayMinutes, score);

        // Отправляем ответ клиенту и завершаем RPC
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // ─── Демонстрационная бизнес-логика ──────────────────────────────

    /**
     * Оценка времени чтения на основе жанра.
     * В реальном приложении — ML-модель или API внешнего сервиса.
     */
    private int estimateStayTime(int price, int area) {
        int base = 0;
        if (price > 10000 && area > 50) {
            base = 1440;
        } else if (price < 10000 && area > 50) {
            base = 2880;
        } else if (price > 10000 && area < 50) {
            base = 720;
        } else if (price < 10000 && area < 50) {
            base = 720;
        }
        return base;
    }

    /**
     * Рекомендательный балл (0.0—10.0).
     * Демонстрационная формула: классика получает высокий балл.
     */
    private double calculateRecommendationScore(int price, int area) {
        double base = 7.0;
        if (price > 5000 && price < 20000) base += 1.5;   // классика
        if (area > 50) base += 0.5;
        if (area > 25 && area < 50) base += 1.0;
        return Math.min(base, 10.0);
    }
}
