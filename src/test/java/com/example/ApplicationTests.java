package com.example;

import com.example.service.Impl.BestPriceProviderImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.helper.Commodity;
import com.example.helper.EmptyPolicy;
import com.example.helper.Shop;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootTest
class ApplicationTests {

    private static final Logger log =
            LoggerFactory.getLogger(ApplicationTests.class);

        @Test
        void sequentialUpdatesProduceCorrectMinMax() {
            var provider = new BestPriceProviderImpl(EmptyPolicy.THROW);
            provider.priceUpdate(Shop.STARBUCKS, Commodity.COFFEE, 4.50);
            provider.priceUpdate(Shop.TOAST_BOX, Commodity.COFFEE, 3.90);
            provider.priceUpdate(Shop.COFFEE_BEAN, Commodity.COFFEE, 5.00);
            provider.priceUpdate(Shop.KOMALA_VILAS, Commodity.COFFEE, 2.50);

            provider.priceUpdate(Shop.STARBUCKS, Commodity.TEA, 4.50);
            provider.priceUpdate(Shop.TOAST_BOX, Commodity.TEA, 3.90);
            provider.priceUpdate(Shop.COFFEE_BEAN, Commodity.TEA, 5.00);
            provider.priceUpdate(Shop.KOMALA_VILAS, Commodity.TEA, 6.50);


            log.info("Price check sequantilly Coffee:  minprice={}",
                    provider.minPrice(Commodity.COFFEE));

            log.info("Price check sequantilly cofee:  maxprice={}",
                    provider.maxPrice(Commodity.COFFEE));

            log.info("Price check sequantilly Tea:  maxprice={}",
                    provider.minPrice(Commodity.TEA));

            log.info("Price check sequantilly Tea:  maxprice={}",
                    provider.maxPrice(Commodity.TEA));

            assertEquals(2.50, provider.minPrice(Commodity.COFFEE), 0.0001);
            assertEquals(5.00, provider.maxPrice(Commodity.COFFEE), 0.0001);


        }

        @Test
        void sameShopUpdateSamePriceIsNoOp() {
            var provider = new BestPriceProviderImpl(EmptyPolicy.RETURN_NAN);
            provider.priceUpdate(Shop.STARBUCKS, Commodity.TEA, 2.50);
            provider.priceUpdate(Shop.STARBUCKS, Commodity.TEA, 2.50); // no structural change
            assertEquals(2.50, provider.minPrice(Commodity.TEA), 0.0001);
            assertEquals(2.50, provider.maxPrice(Commodity.TEA), 0.0001);

            log.info("Price check  Sameprice update Tea:  minprice={}",
                    provider.minPrice(Commodity.TEA));

            log.info("Price check Sameprice update Tea:  maxprice={}",
                    provider.maxPrice(Commodity.TEA));


        }

        @Test
        void concurrentUpdates() throws InterruptedException {
            var provider = new BestPriceProviderImpl(EmptyPolicy.RETURN_NAN);

            int updaters = 8;
            int queries = 8;
            int ops = 100;

            ExecutorService es = Executors.newFixedThreadPool(updaters + queries);
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(updaters + queries);

            IntStream.range(0, updaters).forEach(i -> es.submit(() -> {
                try {
                    start.await();
                    for (int k = 0; k < ops; k++) {
                        provider.priceUpdate(Shop.values()[k % Shop.values().length],
                                Commodity.values()[k % Commodity.values().length],
                                1.0 + (k % 10));
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            }));

            IntStream.range(0, queries).forEach(i -> es.submit(() -> {
                try {
                    start.await();
                    for (int k = 0; k < ops; k++) {
                        provider.minPrice(Commodity.values()[k % Commodity.values().length]);
                        provider.maxPrice(Commodity.values()[k % Commodity.values().length]);

                       // log.info("k={}", Commodity.values()[k % Commodity.values().length] );
                    }
                } catch (Exception ignored) {
                } finally {
                    done.countDown();
                }
            }));

            start.countDown();
            assertTrue(done.await(30, TimeUnit.SECONDS), "tasks should finish in time");

            log.info("Thread Price check  Coffee:  minprice={}",
                    provider.minPrice(Commodity.COFFEE));

            log.info("Thread Price check cofee:  maxprice={}",
                    provider.maxPrice(Commodity.COFFEE));

            log.info("Thread Price check Tea:  minprice={}",
                    provider.minPrice(Commodity.TEA));

            log.info("Thread Price check Tea:  maxprice={}",
                    provider.maxPrice(Commodity.TEA));
            es.shutdownNow();
        }


}
