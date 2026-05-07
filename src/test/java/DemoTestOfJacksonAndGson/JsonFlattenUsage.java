package DemoTestOfJacksonAndGson;

import com.automation.utils.JsonFlattenUtil;

import java.util.List;

public class JsonFlattenUsage {

    public static void main(String[] args) {

        String json = "{ \"order\": { \"payment\": { \"paymentId\": \"12345\" }, "
                + "\"items\": [{ \"product\": { \"id\": \"P001\" } }, { \"product\": { \"id\": \"P002\" } }] }, "
                + "\"transactions\": [{ \"paymentId\": \"67890\" }, { \"paymentId\": \"11223\" }] }";

        // Read all paymentIds
        List<String> paymentIds = JsonFlattenUtil.getValuesByKey(json, "paymentId");
        System.out.println("Payment IDs: " + paymentIds);

        // Read all product IDs
        List<String> productIds = JsonFlattenUtil.getValuesByKey(json, "id");
        System.out.println("Product IDs: " + productIds);

        /***
         * Output:
         * Payment IDs: [12345, 67890, 11223]
         * Product IDs: [P001, P002]
         */
    }
}
