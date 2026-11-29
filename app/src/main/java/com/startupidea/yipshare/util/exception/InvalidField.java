package com.startupidea.yipshare.util.exception;

import com.startupidea.yipshare.dto.user.RegistrationField;
import androidx.annotation.StringRes;


public class InvalidField extends AppException {

    private final RegistrationField field;

    public InvalidField(RegistrationField field, @StringRes int messageRes) {
        super("Invalid value for " + field, messageRes);
        this.field = field;
    }

    public RegistrationField getField() {
        return field;
    }
}
