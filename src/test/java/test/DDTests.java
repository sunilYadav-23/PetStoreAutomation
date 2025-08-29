package test;

import org.testng.Assert;
import org.testng.annotations.Test;

import endspoint.UserEndPoints;
import io.restassured.response.Response;
import payload.User;
import utilities.DataProviders;

public class DDTests {

	@Test(priority = 1, dataProvider = "Data", dataProviderClass = DataProviders.class, retryAnalyzer = endspoint.RetryAnalyzer.class)
	public void testPostuser(String userID, String userName, String fname, String lname, String useremail, String pwd,
			String ph) {
		User userPayload = new User();

		userPayload.setId(Integer.parseInt(userID));
		userPayload.setUsername(userName);
		userPayload.setFirstname(fname);
		userPayload.setLasname(lname);
		userPayload.setEmail(useremail);
		userPayload.setPassword(pwd);
		userPayload.setPhone(ph);

		Response response = UserEndPoints.createUser(userPayload);
		Assert.assertEquals(response.getStatusCode(), 200);

	}

	@Test(priority = 2, dataProvider = "UserNames", dataProviderClass = DataProviders.class, dependsOnMethods = {
			"testPostuser" }, retryAnalyzer = endspoint.RetryAnalyzer.class)
	public void testGetUser(String userName) {
		Response response = UserEndPoints.getUser(userName);
		Assert.assertEquals(response.getStatusCode(), 200);

	}

	@Test(priority = 3, dataProvider = "UserNames", dataProviderClass = DataProviders.class, dependsOnMethods = {
			"testPostuser", "testGetUser" }, retryAnalyzer = endspoint.RetryAnalyzer.class)
	public void testDeleteUserByName(String userName) {
		Response response = UserEndPoints.deleteUser(userName);
		Assert.assertEquals(response.getStatusCode(), 200);

	}

}
