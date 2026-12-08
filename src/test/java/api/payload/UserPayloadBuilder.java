package api.payload;

import api.pojo.User;

public class UserPayloadBuilder {

    public static User createUserPayload(
            int id,
            String username,
            String firstName,
            String lastName,
            String email,
            String password,
            String phone,
            int userStatus) {

        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setUserStatus(userStatus);
        return user;
    }
}
