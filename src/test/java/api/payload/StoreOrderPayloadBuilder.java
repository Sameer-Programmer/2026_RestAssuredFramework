package api.payload;

import api.pojo.StoreOrder;

public class StoreOrderPayloadBuilder {

    public static StoreOrder createStoreOrderPayload(
            long petId,
            String quantity,
            String shipDate,
            String status,
            String complete) {
        return new StoreOrder(
                petId,
                Integer.parseInt(quantity),
                shipDate,
                status,
                Boolean.parseBoolean(complete));
    }
}
