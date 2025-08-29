//package test;
//
//
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//import org.testng.Assert;
//import org.testng.annotations.BeforeClass;
//import org.testng.annotations.Test;
//
//import com.github.javafaker.Faker;
//
//import endspoint.UserEndPoints;
//import io.restassured.response.Response;
//import payload.User;
//
//public class UserTests {
//	Faker faker;
//	User userPayload;
//	public Logger logger;
//	
//
//	@BeforeClass
//	void setup() {
//		faker = new Faker();
//		userPayload = new User();
//		userPayload.setId(faker.idNumber().hashCode());
//		userPayload.setUsername(faker.name().username());
//		userPayload.setFirstname(faker.name().firstName());
//		userPayload.setLasname(faker.name().lastName());
//		userPayload.setEmail(faker.internet().emailAddress());
//		userPayload.setPassword(faker.internet().password());
//		userPayload.setPhone(faker.phoneNumber().cellPhone());
//		logger= LogManager.getLogger(this.getClass());
//		
//		logger.debug("debugging.....");
//
//	}
//
//	@Test (priority = 1)
//	public void testPostUser(){
//		logger.info("********** Creating user  ***************");
//
//		Response response = UserEndPoints.createUser(userPayload);
//		response.then().log().all();
//		Assert.assertEquals(response.statusCode(), 200);
//
//		logger.info("**********User is created  ***************");
//
//	}
//
//	@Test(priority = 2,dependsOnMethods = {"testPostUser"})
//	public void testGetUserByName(){
//		logger.info("********** Reading User Info ***************");
//		Response response = UserEndPoints.getUser(this.userPayload.getUsername());
//		response.then().log().all();
//		Assert.assertEquals(response.getStatusCode(), 200);
//		
//		logger.info("********** User info is displayed ***************");
//	}
//
//	@Test(priority = 3,dependsOnMethods = {"testGetUserByName"})
//	public void testUpdateUserByName() {
//
//		logger.info("********** Updating User ***************");
//		userPayload.setFirstname(faker.name().firstName());
//		userPayload.setLasname(faker.name().lastName());
//		userPayload.setEmail(faker.internet().emailAddress());
//
//		Response respone = UserEndPoints.updateUser(this.userPayload.getUsername(), userPayload);
//		respone.then().log().all();
//		Assert.assertEquals(respone.statusCode(), 200);
//		
//		logger.info("********** User Updated ***************");
//	}
//
//	@Test(priority = 4,dependsOnMethods = {"testUpdateUserByName"})
//	public void testDeleteUserByName() {
//		logger.info("********** Deleting User ***************");
//		Response respone = UserEndPoints.deleteUser(this.userPayload.getUsername());
//		respone.then().log().all();
//		Assert.assertEquals(respone.statusCode(), 200);
//		Response responseAfterDelete = UserEndPoints.getUser(this.userPayload.getUsername());
//		Assert.assertEquals(responseAfterDelete.getStatusCode(), 404);
//		logger.info("********** User Deleted ***************");
//	}
//	
//
//}
package test;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.github.javafaker.Faker;

import endspoint.UserEndPoints;
import io.restassured.response.Response;
import payload.User;

public class UserTests {
    Faker faker;
    User userPayload;
    public Logger logger;

    // Retry analyzer class
  

    @BeforeClass
    void setup() {
        faker = new Faker();
        userPayload = new User();
        userPayload.setId(faker.idNumber().hashCode());
        // Ensure username is unique by appending timestamp
        userPayload.setUsername(faker.name().username() + System.currentTimeMillis());
        userPayload.setFirstname(faker.name().firstName());
        userPayload.setLasname(faker.name().lastName());
        userPayload.setEmail(faker.internet().emailAddress());
        userPayload.setPassword(faker.internet().password());
        userPayload.setPhone(faker.phoneNumber().cellPhone());
        logger = LogManager.getLogger(this.getClass());
        logger.debug("debugging.....");
    }

    @Test(priority = 1, retryAnalyzer = endspoint.RetryAnalyzer.class)
    public void testPostUser() throws InterruptedException {
        logger.info("********** Creating user  ***************");
        Response response = UserEndPoints.createUser(userPayload);
        response.then().log().all();
        Assert.assertEquals(response.statusCode(), 200);
        logger.info("********** User is created  ***************");
        Thread.sleep(500); // Wait for backend sync
    }

    @Test(priority = 2, dependsOnMethods = {"testPostUser"}, retryAnalyzer =endspoint.RetryAnalyzer.class)
    public void testGetUserByName() throws InterruptedException {
        logger.info("********** Reading User Info ***************");
        Response response = UserEndPoints.getUser(this.userPayload.getUsername());
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("********** User info is displayed ***************");
        Thread.sleep(500);
    }

    @Test(priority = 3, dependsOnMethods = {"testGetUserByName"}, retryAnalyzer =endspoint.RetryAnalyzer.class)
    public void testUpdateUserByName() throws InterruptedException {
        logger.info("********** Updating User ***************");
        userPayload.setFirstname(faker.name().firstName());
        userPayload.setLasname(faker.name().lastName());
        userPayload.setEmail(faker.internet().emailAddress());
        Response respone = UserEndPoints.updateUser(this.userPayload.getUsername(), userPayload);
        respone.then().log().all();
        Assert.assertEquals(respone.statusCode(), 200);
        logger.info("********** User Updated ***************");
        Thread.sleep(500);
    }

    @Test(priority = 4, dependsOnMethods = {"testUpdateUserByName"}, retryAnalyzer = endspoint.RetryAnalyzer.class)
    public void testDeleteUserByName() throws InterruptedException {
        logger.info("********** Deleting User ***************");
        Response respone = UserEndPoints.deleteUser(this.userPayload.getUsername());
        respone.then().log().all();
        Assert.assertEquals(respone.statusCode(), 200);
        Thread.sleep(500); // Wait before verifying deletion
        Response responseAfterDelete = UserEndPoints.getUser(this.userPayload.getUsername());
        Assert.assertEquals(responseAfterDelete.getStatusCode(), 404);
        logger.info("********** User Deleted ***************");
    }
}

