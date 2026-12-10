For Java Developer

Coding challenge for the 1st technical interview. Please complete the coding challenge before the interview.

You’re building a service that receives live price updates for beverages from multiple coffee shop feeds and provides queries to retrieve the lowest and highest price for a given commodity across all reporting shops.

You are provided a starter class and enums. Your job is to implement the methods to store updates and answer queries efficiently and correctly.

When implementing or extending the BestPriceProvider, keep the following design aspects in mind. These points may be explored during discussion in the interview and can guide you toward a more robust solution.

·       Concurrency & Thread‑Safety

·       High‑Frequency Updates

·       Extensibility

Note:

·       You may change methods, variables, add private helper methods, fields, and imports as needed.

·       You may build and run this in IntelliJ, Eclipse, VS Code, or any IDE of your choice during the discussion.

·       Feel free to add test cases, helper utilities, or logging if needed.

=================================Code Below, save as BestPriceProvider.java =================

package interview.question;

 

import org.jetbrains.annotations.NotNull;

 

enum Shop {

TOAST_BOX, STARBUCKS, COFFEE_BEAN, KOMALA_VILAS;

}

 

enum Commodity {

COFFEE, TEA, ICE_TEA, ICE_COFFEE;

}

 

public class BestPriceProvider {

 

/**

* This method will be called by various Shop price feeds

* to send their latest price for a commodity.

*

* @param shop

* @param commodity

* @param price

*/

public void priceUpdate(@NotNull Shop shop, @NotNull Commodity commodity, double price) {

// TODO: Implement

}

 

/**

* This method returns the minimum price provided by any of the Shops

* for a commodity.

*

* @param commodity

* @return

*/

public double minPrice(@NotNull Commodity commodity) {

// TODO: Implement

throw new IllegalStateException("Waiting to be implemented");

}

 

/**

* This method returns the maximum price provided by any of the Shops

* for a commodity.

*

* @param commodity

* @return

*/

public double maxPrice(@NotNull Commodity commodity) {

// TODO: Implement

throw new IllegalStateException("Waiting to be implemented");

}

}

 
