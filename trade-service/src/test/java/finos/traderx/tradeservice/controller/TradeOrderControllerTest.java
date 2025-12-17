package finos.traderx.tradeservice.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import finos.traderx.messaging.PubSubException;
import finos.traderx.messaging.Publisher;
import finos.traderx.tradeservice.exceptions.ResourceNotFoundException;
import finos.traderx.tradeservice.model.Account;
import finos.traderx.tradeservice.model.Security;
import finos.traderx.tradeservice.model.TradeOrder;
import finos.traderx.tradeservice.model.TradeSide;

@ExtendWith(MockitoExtension.class)
class TradeOrderControllerTest {

    @Mock
    private Publisher<TradeOrder> tradePublisher;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TradeOrderController controller;

    private static final String REFERENCE_DATA_SERVICE_URL = "http://localhost:18085";
    private static final String ACCOUNT_SERVICE_URL = "http://localhost:18088";

    @BeforeEach
    void setUp() throws Exception {
        setPrivateField(controller, "referenceDataServiceAddress", REFERENCE_DATA_SERVICE_URL);
        setPrivateField(controller, "accountServiceAddress", ACCOUNT_SERVICE_URL);
        setPrivateField(controller, "restTemplate", restTemplate);
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private Method getPrivateMethod(String methodName, Class<?>... parameterTypes) throws Exception {
        Method method = TradeOrderController.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    @Nested
    @DisplayName("validateTicker Tests")
    class ValidateTickerTests {

        @Test
        @DisplayName("Should return true when reference data service returns 200 OK with valid Security")
        void validateTicker_Success_ReturnsTrue() throws Exception {
            String ticker = "AAPL";
            String expectedUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/" + ticker;
            Security security = new Security(ticker, "Apple Inc.");

            when(restTemplate.getForEntity(expectedUrl, Security.class))
                    .thenReturn(ResponseEntity.ok(security));

            Method validateTicker = getPrivateMethod("validateTicker", String.class);
            boolean result = (boolean) validateTicker.invoke(controller, ticker);

            assertTrue(result);
            verify(restTemplate).getForEntity(expectedUrl, Security.class);
        }

        @Test
        @DisplayName("Should return false when reference data service returns 404 Not Found")
        void validateTicker_NotFound_ReturnsFalse() throws Exception {
            String ticker = "INVALID";
            String expectedUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/" + ticker;

            when(restTemplate.getForEntity(expectedUrl, Security.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

            Method validateTicker = getPrivateMethod("validateTicker", String.class);
            boolean result = (boolean) validateTicker.invoke(controller, ticker);

            assertFalse(result);
            verify(restTemplate).getForEntity(expectedUrl, Security.class);
        }

        @Test
        @DisplayName("Should return false when reference data service returns other HTTP errors")
        void validateTicker_OtherHttpError_ReturnsFalse() throws Exception {
            String ticker = "AAPL";
            String expectedUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/" + ticker;

            when(restTemplate.getForEntity(expectedUrl, Security.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.INTERNAL_SERVER_ERROR));

            Method validateTicker = getPrivateMethod("validateTicker", String.class);
            boolean result = (boolean) validateTicker.invoke(controller, ticker);

            assertFalse(result);
            verify(restTemplate).getForEntity(expectedUrl, Security.class);
        }

        @Test
        @DisplayName("Should construct correct URL with referenceDataServiceAddress and ticker")
        void validateTicker_ConstructsCorrectUrl() throws Exception {
            String ticker = "MSFT";
            String expectedUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/" + ticker;
            Security security = new Security(ticker, "Microsoft Corporation");

            when(restTemplate.getForEntity(expectedUrl, Security.class))
                    .thenReturn(ResponseEntity.ok(security));

            Method validateTicker = getPrivateMethod("validateTicker", String.class);
            validateTicker.invoke(controller, ticker);

            verify(restTemplate).getForEntity(eq(expectedUrl), eq(Security.class));
        }

        @Test
        @DisplayName("Should return false when reference data service returns 400 Bad Request")
        void validateTicker_BadRequest_ReturnsFalse() throws Exception {
            String ticker = "BAD";
            String expectedUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/" + ticker;

            when(restTemplate.getForEntity(expectedUrl, Security.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST));

            Method validateTicker = getPrivateMethod("validateTicker", String.class);
            boolean result = (boolean) validateTicker.invoke(controller, ticker);

            assertFalse(result);
        }

        @Test
        @DisplayName("Should return false when reference data service returns 503 Service Unavailable")
        void validateTicker_ServiceUnavailable_ReturnsFalse() throws Exception {
            String ticker = "AAPL";
            String expectedUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/" + ticker;

            when(restTemplate.getForEntity(expectedUrl, Security.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.SERVICE_UNAVAILABLE));

            Method validateTicker = getPrivateMethod("validateTicker", String.class);
            boolean result = (boolean) validateTicker.invoke(controller, ticker);

            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("validateAccount Tests")
    class ValidateAccountTests {

        @Test
        @DisplayName("Should return true when account service returns 200 OK with valid Account")
        void validateAccount_Success_ReturnsTrue() throws Exception {
            Integer accountId = 123;
            String expectedUrl = ACCOUNT_SERVICE_URL + "//account/" + accountId;
            Account account = new Account(accountId, "Test Account");

            when(restTemplate.getForEntity(expectedUrl, Account.class))
                    .thenReturn(ResponseEntity.ok(account));

            Method validateAccount = getPrivateMethod("validateAccount", Integer.class);
            boolean result = (boolean) validateAccount.invoke(controller, accountId);

            assertTrue(result);
            verify(restTemplate).getForEntity(expectedUrl, Account.class);
        }

        @Test
        @DisplayName("Should return false when account service returns 404 Not Found")
        void validateAccount_NotFound_ReturnsFalse() throws Exception {
            Integer accountId = 999;
            String expectedUrl = ACCOUNT_SERVICE_URL + "//account/" + accountId;

            when(restTemplate.getForEntity(expectedUrl, Account.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

            Method validateAccount = getPrivateMethod("validateAccount", Integer.class);
            boolean result = (boolean) validateAccount.invoke(controller, accountId);

            assertFalse(result);
            verify(restTemplate).getForEntity(expectedUrl, Account.class);
        }

        @Test
        @DisplayName("Should return false when account service returns other HTTP errors")
        void validateAccount_OtherHttpError_ReturnsFalse() throws Exception {
            Integer accountId = 123;
            String expectedUrl = ACCOUNT_SERVICE_URL + "//account/" + accountId;

            when(restTemplate.getForEntity(expectedUrl, Account.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.INTERNAL_SERVER_ERROR));

            Method validateAccount = getPrivateMethod("validateAccount", Integer.class);
            boolean result = (boolean) validateAccount.invoke(controller, accountId);

            assertFalse(result);
            verify(restTemplate).getForEntity(expectedUrl, Account.class);
        }

        @Test
        @DisplayName("Should construct correct URL with accountServiceAddress and id")
        void validateAccount_ConstructsCorrectUrl() throws Exception {
            Integer accountId = 456;
            String expectedUrl = ACCOUNT_SERVICE_URL + "//account/" + accountId;
            Account account = new Account(accountId, "Another Account");

            when(restTemplate.getForEntity(expectedUrl, Account.class))
                    .thenReturn(ResponseEntity.ok(account));

            Method validateAccount = getPrivateMethod("validateAccount", Integer.class);
            validateAccount.invoke(controller, accountId);

            verify(restTemplate).getForEntity(eq(expectedUrl), eq(Account.class));
        }

        @Test
        @DisplayName("Should return false when account service returns 400 Bad Request")
        void validateAccount_BadRequest_ReturnsFalse() throws Exception {
            Integer accountId = -1;
            String expectedUrl = ACCOUNT_SERVICE_URL + "//account/" + accountId;

            when(restTemplate.getForEntity(expectedUrl, Account.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST));

            Method validateAccount = getPrivateMethod("validateAccount", Integer.class);
            boolean result = (boolean) validateAccount.invoke(controller, accountId);

            assertFalse(result);
        }

        @Test
        @DisplayName("Should return false when account service returns 503 Service Unavailable")
        void validateAccount_ServiceUnavailable_ReturnsFalse() throws Exception {
            Integer accountId = 123;
            String expectedUrl = ACCOUNT_SERVICE_URL + "//account/" + accountId;

            when(restTemplate.getForEntity(expectedUrl, Account.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.SERVICE_UNAVAILABLE));

            Method validateAccount = getPrivateMethod("validateAccount", Integer.class);
            boolean result = (boolean) validateAccount.invoke(controller, accountId);

            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("createTradeOrder Publishing Tests")
    class CreateTradeOrderPublishingTests {

        @Test
        @DisplayName("Should successfully publish trade order when both validations pass")
        void createTradeOrder_BothValidationsPass_PublishesSuccessfully() throws Exception {
            TradeOrder tradeOrder = new TradeOrder("order-1", 123, "AAPL", TradeSide.Buy, 100);
            String tickerUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/AAPL";
            String accountUrl = ACCOUNT_SERVICE_URL + "//account/123";

            when(restTemplate.getForEntity(tickerUrl, Security.class))
                    .thenReturn(ResponseEntity.ok(new Security("AAPL", "Apple Inc.")));
            when(restTemplate.getForEntity(accountUrl, Account.class))
                    .thenReturn(ResponseEntity.ok(new Account(123, "Test Account")));

            ResponseEntity<TradeOrder> response = controller.createTradeOrder(tradeOrder);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(tradeOrder, response.getBody());
            verify(tradePublisher).publish("/trades", tradeOrder);
        }

        @Test
        @DisplayName("Should throw RuntimeException with correct message when PubSubException occurs")
        void createTradeOrder_PubSubException_ThrowsRuntimeException() throws Exception {
            TradeOrder tradeOrder = new TradeOrder("order-1", 123, "AAPL", TradeSide.Buy, 100);
            String tickerUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/AAPL";
            String accountUrl = ACCOUNT_SERVICE_URL + "//account/123";

            when(restTemplate.getForEntity(tickerUrl, Security.class))
                    .thenReturn(ResponseEntity.ok(new Security("AAPL", "Apple Inc.")));
            when(restTemplate.getForEntity(accountUrl, Account.class))
                    .thenReturn(ResponseEntity.ok(new Account(123, "Test Account")));
            doThrow(new PubSubException("Connection failed"))
                    .when(tradePublisher).publish("/trades", tradeOrder);

            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                controller.createTradeOrder(tradeOrder);
            });

            assertEquals("Failed to publish trade order", exception.getMessage());
            assertTrue(exception.getCause() instanceof PubSubException);
        }

        @Test
        @DisplayName("Should not attempt publishing when security validation fails")
        void createTradeOrder_SecurityValidationFails_DoesNotPublish() throws Exception {
            TradeOrder tradeOrder = new TradeOrder("order-1", 123, "INVALID", TradeSide.Buy, 100);
            String tickerUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/INVALID";

            when(restTemplate.getForEntity(tickerUrl, Security.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

            assertThrows(ResourceNotFoundException.class, () -> {
                controller.createTradeOrder(tradeOrder);
            });

            verify(tradePublisher, never()).publish(anyString(), any(TradeOrder.class));
        }

        @Test
        @DisplayName("Should not attempt publishing when account validation fails")
        void createTradeOrder_AccountValidationFails_DoesNotPublish() throws Exception {
            TradeOrder tradeOrder = new TradeOrder("order-1", 999, "AAPL", TradeSide.Buy, 100);
            String tickerUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/AAPL";
            String accountUrl = ACCOUNT_SERVICE_URL + "//account/999";

            when(restTemplate.getForEntity(tickerUrl, Security.class))
                    .thenReturn(ResponseEntity.ok(new Security("AAPL", "Apple Inc.")));
            when(restTemplate.getForEntity(accountUrl, Account.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

            assertThrows(ResourceNotFoundException.class, () -> {
                controller.createTradeOrder(tradeOrder);
            });

            verify(tradePublisher, never()).publish(anyString(), any(TradeOrder.class));
        }

        @Test
        @DisplayName("Should call publisher with topic '/trades' and trade order object")
        void createTradeOrder_Success_CallsPublisherWithCorrectArguments() throws Exception {
            TradeOrder tradeOrder = new TradeOrder("order-2", 456, "MSFT", TradeSide.Sell, 50);
            String tickerUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/MSFT";
            String accountUrl = ACCOUNT_SERVICE_URL + "//account/456";

            when(restTemplate.getForEntity(tickerUrl, Security.class))
                    .thenReturn(ResponseEntity.ok(new Security("MSFT", "Microsoft Corporation")));
            when(restTemplate.getForEntity(accountUrl, Account.class))
                    .thenReturn(ResponseEntity.ok(new Account(456, "Another Account")));

            controller.createTradeOrder(tradeOrder);

            verify(tradePublisher).publish(eq("/trades"), eq(tradeOrder));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException with correct message when security not found")
        void createTradeOrder_SecurityNotFound_ThrowsResourceNotFoundExceptionWithMessage() throws Exception {
            TradeOrder tradeOrder = new TradeOrder("order-1", 123, "UNKNOWN", TradeSide.Buy, 100);
            String tickerUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/UNKNOWN";

            when(restTemplate.getForEntity(tickerUrl, Security.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

            ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
                controller.createTradeOrder(tradeOrder);
            });

            assertEquals("UNKNOWN not found in Reference data service.", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException with correct message when account not found")
        void createTradeOrder_AccountNotFound_ThrowsResourceNotFoundExceptionWithMessage() throws Exception {
            TradeOrder tradeOrder = new TradeOrder("order-1", 888, "AAPL", TradeSide.Buy, 100);
            String tickerUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/AAPL";
            String accountUrl = ACCOUNT_SERVICE_URL + "//account/888";

            when(restTemplate.getForEntity(tickerUrl, Security.class))
                    .thenReturn(ResponseEntity.ok(new Security("AAPL", "Apple Inc.")));
            when(restTemplate.getForEntity(accountUrl, Account.class))
                    .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

            ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
                controller.createTradeOrder(tradeOrder);
            });

            assertEquals("888 not found in Account service.", exception.getMessage());
        }

        @Test
        @DisplayName("Should return the same trade order in response body on success")
        void createTradeOrder_Success_ReturnsSameTradeOrder() throws Exception {
            TradeOrder tradeOrder = new TradeOrder("order-3", 789, "GOOGL", TradeSide.Buy, 25);
            String tickerUrl = REFERENCE_DATA_SERVICE_URL + "//stocks/GOOGL";
            String accountUrl = ACCOUNT_SERVICE_URL + "//account/789";

            when(restTemplate.getForEntity(tickerUrl, Security.class))
                    .thenReturn(ResponseEntity.ok(new Security("GOOGL", "Alphabet Inc.")));
            when(restTemplate.getForEntity(accountUrl, Account.class))
                    .thenReturn(ResponseEntity.ok(new Account(789, "Google Account")));

            ResponseEntity<TradeOrder> response = controller.createTradeOrder(tradeOrder);

            assertSame(tradeOrder, response.getBody());
        }
    }
}
