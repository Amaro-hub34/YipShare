package com.startupidea.yipshare.database.repository;

import com.startupidea.yipshare.dto.user.LoginPayload;
import com.startupidea.yipshare.dto.user.ProfilePayload;
import com.startupidea.yipshare.dto.user.RegistrationPayload;
import com.startupidea.yipshare.dto.user.User;
import com.startupidea.yipshare.dto.user.UserProfile;
import java.util.Optional;

public interface UserRepository {

    Optional<User> tryLogin(LoginPayload payload);

    User createUser(RegistrationPayload payload);

    Optional<UserProfile> getUserProfileById(String id);

    void modifyUser(String id, ProfilePayload payload, String newPassword, String currentPassword);

    void modifyProfilePicture(String id, String imageUri);

    void deleteUser(String id);

    boolean isActiveUser(String id);
}
