package com.startupidea.yipshare.database.repository;

import com.startupidea.yipshare.dto.user.LoginPayload;
import com.startupidea.yipshare.dto.user.ProfilePayload;
import com.startupidea.yipshare.dto.user.RegistrationField;
import com.startupidea.yipshare.dto.user.RegistrationPayload;
import com.startupidea.yipshare.dto.user.User;
import com.startupidea.yipshare.dto.user.UserProfile;
import com.startupidea.yipshare.util.exception.InvalidField;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.startupidea.yipshare.R;
import com.startupidea.yipshare.database.driver.DatabaseContract.Users;
import com.startupidea.yipshare.database.driver.DatabaseDriver;
import com.startupidea.yipshare.util.exception.UnauthorizedException;
import com.startupidea.yipshare.util.ImageFileUtil;
import com.startupidea.yipshare.util.PasswordHashUtil;

import java.util.Optional;

public class UserDAO implements UserRepository {

    private static final String[] loginColumns = {Users.ID, Users.PASSWORD_HASH};

    private static final String[] profileColumns = {Users.ID, Users.USERNAME, Users.NAME, Users.PATERNAL_SURNAME,
            Users.MATERNAL_SURNAME, Users.PHONE_NUMBER, Users.EMAIL, Users.COMPUTED_RATING, Users.PROFILE_PICTURE};

    private static final String[] idColumn = {Users.ID};

    private static final String[] passwordColumn = {Users.PASSWORD_HASH};

    private static final String activeByUsername = Users.USERNAME + " = ? AND " + Users.STATE + " = 'active'";

    private static final String activeById = Users.ID + " = ? AND " + Users.STATE + " = 'active'";

    private static final String byId = Users.ID + " = ?";

    // Un usuario nuevo todavía no tiene id; -1 nunca lo genera AUTOINCREMENT
    private static final String NO_ID = "-1";

    private final DatabaseDriver databaseDriver;
    private final Context context;

    public UserDAO(Context context) {
        this.databaseDriver = DatabaseDriver.getInstance(context);
        this.context = context.getApplicationContext();
    }

    @Override
    public Optional<User> tryLogin(LoginPayload payload) {
        try (Cursor cursor = databaseDriver.getReadableDatabase().query(Users.TABLE, loginColumns,
                activeByUsername, new String[]{payload.getUsername().trim()}, null, null, null)) {
            if (!cursor.moveToFirst() || !PasswordHashUtil.matches(payload.getPassword(), cursor.getString(1))) return Optional.empty();
            return Optional.of(new User(cursor.getString(0), payload.getUsername().trim()));
        }
    }

    @Override
    public User createUser(RegistrationPayload payload) {
        ensureUnique(NO_ID, payload.getUsername(), payload.getEmail(), payload.getPhoneNumber());

        ContentValues values = new ContentValues();
        values.put(Users.USERNAME, payload.getUsername());
        values.put(Users.EMAIL, payload.getEmail());
        values.put(Users.PHONE_NUMBER, payload.getPhoneNumber());
        values.put(Users.PASSWORD_HASH, PasswordHashUtil.hash(payload.getPassword()));
        values.put(Users.NAME, payload.getFirstNames());
        values.put(Users.PATERNAL_SURNAME, payload.getPaternalLastName());
        values.put(Users.MATERNAL_SURNAME, payload.getMaternalLastName());
        String id = String.valueOf(databaseDriver.getWritableDatabase().insertOrThrow(Users.TABLE, null, values));
        return new User(id, payload.getUsername());
    }

    @Override
    public Optional<UserProfile> getUserProfileById(String id) {
        try (Cursor cursor = databaseDriver.getReadableDatabase().query(Users.TABLE, profileColumns,
                activeById, new String[]{id}, null, null, null)) {
            if (!cursor.moveToFirst()) return Optional.empty();
            return Optional.of(new UserProfile(
                    cursor.getString(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6),
                    cursor.getInt(7),
                    cursor.getString(8)));
        }
    }

    @Override
    public void modifyUser(String id, ProfilePayload payload, String newPassword, String currentPassword) {
        if (newPassword != null && !matchesPassword(id, currentPassword)) throw new UnauthorizedException("Current password does not match", R.string.error_contrasena_actual);
        ensureUnique(id, payload.getUsername(), payload.getEmail(), payload.getPhoneNumber());

        ContentValues values = new ContentValues();
        values.put(Users.USERNAME, payload.getUsername());
        values.put(Users.NAME, payload.getFirstNames());
        values.put(Users.PATERNAL_SURNAME, payload.getPaternalLastName());
        values.put(Users.MATERNAL_SURNAME, payload.getMaternalLastName());
        values.put(Users.PHONE_NUMBER, payload.getPhoneNumber());
        values.put(Users.EMAIL, payload.getEmail());
        if (newPassword != null) values.put(Users.PASSWORD_HASH, PasswordHashUtil.hash(newPassword));
        databaseDriver.getWritableDatabase().update(Users.TABLE, values, Users.ID + " = ?", new String[]{id});
    }

    @Override
    public void modifyProfilePicture(String id, String imageUri) {
        ContentValues values = new ContentValues();
        values.put(Users.PROFILE_PICTURE, ImageFileUtil.saveProfilePicture(context, imageUri));
        databaseDriver.getWritableDatabase().update(Users.TABLE, values, Users.ID + " = ?", new String[]{id});
    }

    @Override
    public void deleteUser(String id) {
        ContentValues values = new ContentValues();
        values.put(Users.STATE, "deleted");
        databaseDriver.getWritableDatabase().update(Users.TABLE, values, Users.ID + " = ?", new String[]{id});
    }

    @Override
    public boolean isActiveUser(String id) {
        try (Cursor cursor = databaseDriver.getReadableDatabase().query(Users.TABLE, idColumn,
                activeById, new String[]{id}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    private boolean matchesPassword(String id, String password) {
        try (Cursor cursor = databaseDriver.getReadableDatabase().query(Users.TABLE, passwordColumn,
                byId, new String[]{id}, null, null, null)) {
            return cursor.moveToFirst() && PasswordHashUtil.matches(password, cursor.getString(0));
        }
    }

    private void ensureUnique(String id, String username, String email, String phoneNumber) {
        if (isTaken(Users.USERNAME, username, id)) throw new InvalidField(RegistrationField.USERNAME, R.string.error_usuario_duplicado);
        if (isTaken(Users.EMAIL, email, id)) throw new InvalidField(RegistrationField.EMAIL, R.string.error_correo_duplicado);
        if (isTaken(Users.PHONE_NUMBER, phoneNumber, id)) throw new InvalidField(RegistrationField.PHONE_NUMBER, R.string.error_telefono_duplicado);
    }

    private boolean isTaken(String column, String value, String id) {
        // column siempre es una constante de Users, nunca texto del usuario
        try (Cursor cursor = databaseDriver.getReadableDatabase().query(Users.TABLE, idColumn,
                column + " = ? AND " + Users.ID + " <> ?", new String[]{value, id}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }
}
