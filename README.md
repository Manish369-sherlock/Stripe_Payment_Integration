# Stripe Payment Integration

**Follow a payment from a merchant reference to a verified Stripe Checkout event.** Two Java services separate the application’s transaction record from the Stripe session used to collect payment.

**Java 17 · Spring Boot · Stripe Checkout · MySQL · Resilience4j**

## Payment lifecycle

| Step | Request | Result |
| --- | --- | --- |
| Create | `POST :8082/v1/payments` | Record the payment and issue an internal transaction reference. |
| Initiate | `POST :8082/v1/payments/{txnReference}/initiate` | Pass line items and return URLs to the provider integration. |
| Checkout | `POST :8083/v1/payments` | Create a Stripe Checkout session through the provider service. |
| Confirm | `POST :8082/stripe/webhook` | Verify the signed event and look up the transaction by its provider reference. |

The provider also exposes `GET /v1/payments/{id}` and `POST /v1/payments/{id}/expire` on port `8083`. The [public payment controller](payment-processing-service/src/main/java/com/hulkhiretech/payments/controller/PaymentController.java) and [provider controller](stripe-payment-project/src/main/java/com/hulkhiretech/payments/controller/PaymentController.java) have different contracts despite sharing a path.

## When is a payment successful?

The [webhook controller](payment-processing-service/src/main/java/com/hulkhiretech/payments/controller/StripeWebhookController.java) verifies the payload against `Stripe-Signature`. The [event handler](payment-processing-service/src/main/java/com/hulkhiretech/payments/service/impl/StripeWebhookServiceImpl.java) checks that a `checkout.session.completed` event has session status `complete` and payment status `paid` before sending the matching transaction through success processing.

> A browser redirect alone does not confirm payment. The current asynchronous success and failure branches log events without updating transaction status. Test delayed payment methods separately.

## Local sandbox

Use JDK 17, Maven, MySQL and Stripe test mode. Work with a fresh `payments` schema and test data only.

1. Review and apply the [table definitions](database-feb25/Sprint02/DDL/ddl-script.sql), then the [reference data](database-feb25/Sprint02/DML/dml-script.sql).
2. Configure the processing service’s datasource, `stripe.provider.create.payment.url` (`http://localhost:8083/v1/payments`) and `stripe.endpointSecret`. Supply `stripe.apikey` to the provider service. Use local overrides and a test webhook signing secret.
3. Start the two applications from the repository root in separate terminals.

```sh
mvn -f stripe-payment-project/pom.xml -Plocal spring-boot:run
```

```sh
mvn -f payment-processing-service/pom.xml -Plocal spring-boot:run
```

## Test a transaction

Create a payment with the [creation fields](payment-processing-service/src/main/java/com/hulkhiretech/payments/pojo/CreatePaymentRequest.java). Use the returned transaction reference with the [initiation fields](payment-processing-service/src/main/java/com/hulkhiretech/payments/pojo/InitiatePaymentReq.java). Complete the associated test session and forward its signed webhook to `http://localhost:8082/stripe/webhook`.

Check that the saved provider reference matches the session ID and inspect the transaction status and log. An unrelated sample event may have no matching local record.

For a smaller starting point, inspect [PaymentServiceImplTest](payment-processing-service/src/test/java/com/hulkhiretech/payments/service/impl/PaymentServiceImplTest.java) and run `mvn -f payment-processing-service/pom.xml -Dtest=PaymentServiceImplTest test`.

