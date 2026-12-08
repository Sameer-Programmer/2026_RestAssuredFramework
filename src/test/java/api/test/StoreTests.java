package api.test;

import api.endPoints.StoreEndPoints;
import api.payload.StoreOrderPayloadBuilder;
import api.pojo.StoreOrder;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;

public class StoreTests {

    @Test(
            dependsOnMethods = "api.test.PetTests.testCreatePet",
            dataProvider = "StoreOrderByPetData",
            dataProviderClass = api.utilities.DataProviders.class)
    public void testCreateStoreOrderUsingContextPetId(
            ITestContext context,
            String caseId,
            String quantity,
            String shipDate,
            String status,
            String complete) {
       long petId = (Long) context.getAttribute("petId_"+caseId);
        StoreOrder order = StoreOrderPayloadBuilder.createStoreOrderPayload(
                petId, quantity, shipDate, status, complete);
        Response response = StoreEndPoints.createOrder(order);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getLong("petId"), petId);
        Assert.assertEquals(response.jsonPath().getInt("quantity"), Integer.parseInt(quantity));
        Assert.assertEquals(response.jsonPath().getString("status"), status);
        Assert.assertEquals(response.jsonPath().getBoolean("complete"), Boolean.parseBoolean(complete));
    }
}
