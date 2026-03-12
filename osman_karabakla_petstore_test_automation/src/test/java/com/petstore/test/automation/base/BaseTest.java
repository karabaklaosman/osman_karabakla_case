package com.petstore.test.automation.base;

import com.petstore.test.automation.client.PetStoreClient;
import com.petstore.test.automation.client.RequestSpecProvider;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

@Listeners(io.qameta.allure.testng.AllureTestNg.class)
public abstract class BaseTest {

    protected PetStoreClient client;

    @BeforeMethod
    public void setUp() {
        client = new PetStoreClient(RequestSpecProvider.defaultSpec());
    }
}
