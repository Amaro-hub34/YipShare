package com.startupidea.yipshare.service.user;

import com.startupidea.yipshare.util.UserRules;
import com.startupidea.yipshare.database.repository.UserRepository;
import com.startupidea.yipshare.dto.user.LoginPayload;
import com.startupidea.yipshare.dto.user.ProfilePayload;
import com.startupidea.yipshare.dto.user.RegistrationDraft;
import com.startupidea.yipshare.dto.user.RegistrationField;
import com.startupidea.yipshare.dto.user.User;
import com.startupidea.yipshare.dto.user.UserProfile;
import com.startupidea.yipshare.util.exception.InvalidField;
import com.startupidea.yipshare.R;
import com.startupidea.yipshare.util.exception.BadRequestException;
import com.startupidea.yipshare.util.exception.ResourceNotFound;
import com.startupidea.yipshare.util.exception.UnauthorizedException;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(LoginPayload payload) {
        if (payload.getUsername().trim().isEmpty()) throw new InvalidField(RegistrationField.USERNAME, R.string.error_usuario_vacio);
        if (payload.getPassword().trim().isEmpty()) throw new InvalidField(RegistrationField.PASSWORD, R.string.error_contrasena_vacia);
        if (payload.getUsername().trim().length() < UserRules.USERNAME_MIN_LENGTH
                || !UserRules.PASSWORD.matcher(payload.getPassword()).matches()) {
            throw new ResourceNotFound("Account does not exist", R.string.error_cuenta_no_existe);
        }

        return userRepository.tryLogin(payload).orElseThrow(() -> new ResourceNotFound("Account does not exist", R.string.error_cuenta_no_existe));
    }

    public void validateNames(RegistrationDraft draft) {
        validateName(draft.getPaternalLastName(), RegistrationField.PATERNAL_LAST_NAME);
        validateName(draft.getMaternalLastName(), RegistrationField.MATERNAL_LAST_NAME);
        validateName(draft.getFirstNames(), RegistrationField.FIRST_NAMES);
    }

    public void validateCredentials(RegistrationDraft draft) {
        String password = draft.getPassword();

        validateUsername(draft.getUsername().trim());
        validatePassword(password);
        if (!password.equals(draft.getPasswordConfirmation())) {
            throw new InvalidField(RegistrationField.PASSWORD_CONFIRMATION, R.string.error_contrasena_no_coincide);
        }
        if (UserRules.normalizePhoneNumber(draft.getPhoneNumber()).isEmpty()) {
            throw new InvalidField(RegistrationField.PHONE_NUMBER, R.string.error_telefono_formato);
        }
        validateEmail(draft.getEmail().trim());
    }

    public boolean isActiveSession(String userId) {
        return userId != null && userRepository.isActiveUser(userId);
    }

    public UserProfile getUserProfile(String id) {
        if (id == null) throw new ResourceNotFound("Account does not exist", R.string.error_cuenta_no_existe);
        return userRepository.getUserProfileById(id).orElseThrow(() -> new ResourceNotFound("Account does not exist", R.string.error_cuenta_no_existe));
    }

    public User register(RegistrationDraft draft) {
        validateNames(draft);
        validateCredentials(draft);
        return userRepository.createUser(draft.toPayload());
    }

    public void modifyProfile(String userId, ProfilePayload payload, String newPassword,
                              String passwordConfirmation, String currentPassword) {
        String username = payload.getUsername().trim();

        validateUsername(username);
        validateName(payload.getPaternalLastName(), RegistrationField.PATERNAL_LAST_NAME);
        validateName(payload.getMaternalLastName(), RegistrationField.MATERNAL_LAST_NAME);
        validateName(payload.getFirstNames(), RegistrationField.FIRST_NAMES);
        String phoneNumber = UserRules.normalizePhoneNumber(payload.getPhoneNumber())
                .orElseThrow(() -> new InvalidField(RegistrationField.PHONE_NUMBER, R.string.error_telefono_formato));
        String email = payload.getEmail().trim();
        validateEmail(email);

        boolean changesPassword = !newPassword.isEmpty() || !passwordConfirmation.isEmpty();
        if (changesPassword) {
            validatePassword(newPassword);
            if (!newPassword.equals(passwordConfirmation)) {
                throw new InvalidField(RegistrationField.PASSWORD_CONFIRMATION, R.string.error_contrasena_no_coincide);
            }
            if (currentPassword.isEmpty()) throw new UnauthorizedException("Current password does not match", R.string.error_contrasena_actual);
            if (newPassword.equals(currentPassword)) {
                throw new InvalidField(RegistrationField.PASSWORD, R.string.error_contrasena_igual_actual);
            }
        }
        userRepository.modifyUser(userId, new ProfilePayload(
                username,
                payload.getFirstNames().trim(),
                payload.getPaternalLastName().trim(),
                payload.getMaternalLastName().trim(),
                phoneNumber,
                email), changesPassword ? newPassword : null, changesPassword ? currentPassword : null);
    }

    public void modifyProfilePicture(String userId, String imageUri) {
        if (imageUri == null) throw new BadRequestException("Image could not be read", R.string.error_imagen_invalida);
        userRepository.modifyProfilePicture(userId, imageUri);
    }

    public void deleteAccount(String userId) {
        userRepository.deleteUser(userId);
    }

    private void validateUsername(String username) {
        if (username.isEmpty()) throw new InvalidField(RegistrationField.USERNAME, R.string.error_usuario_vacio);
        if (username.length() < UserRules.USERNAME_MIN_LENGTH) {
            throw new InvalidField(RegistrationField.USERNAME, R.string.error_usuario_corto);
        }
        if (username.length() > UserRules.USERNAME_MAX_LENGTH || !UserRules.USERNAME.matcher(username).matches()) {
            throw new InvalidField(RegistrationField.USERNAME, R.string.error_usuario_formato);
        }
    }

    private void validateEmail(String email) {
        if (email.isEmpty()) throw new InvalidField(RegistrationField.EMAIL, R.string.error_campo_obligatorio);
        if (!UserRules.EMAIL.matcher(email).matches()) throw new InvalidField(RegistrationField.EMAIL, R.string.error_correo_formato);
    }

    private void validatePassword(String password) {
        if (password.trim().isEmpty()) throw new InvalidField(RegistrationField.PASSWORD, R.string.error_contrasena_vacia);
        if (!UserRules.PASSWORD.matcher(password).matches()) {
            throw new InvalidField(RegistrationField.PASSWORD, R.string.error_contrasena_formato);
        }
    }

    private void validateName(String value, RegistrationField field) {
        String name = value.trim();

        if (name.isEmpty()) throw new InvalidField(field, R.string.error_campo_obligatorio);
        if (name.length() > UserRules.NAME_MAX_LENGTH) throw new InvalidField(field, R.string.error_nombre_largo);
        if (!UserRules.NAME.matcher(name).matches()) throw new InvalidField(field, R.string.error_nombre_formato);
    }
}
