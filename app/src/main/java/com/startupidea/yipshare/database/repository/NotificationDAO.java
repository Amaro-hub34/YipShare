package com.startupidea.yipshare.database.repository;

import com.startupidea.yipshare.dto.notification.Notification;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.startupidea.yipshare.database.driver.DatabaseContract.Notifications;
import com.startupidea.yipshare.database.driver.DatabaseDriver;

import java.util.ArrayList;
import java.util.List;

public class NotificationDAO implements NotificationRepository {

    private static final String[] notificationColumns
            = {Notifications.ID, Notifications.HEADER, Notifications.BODY, Notifications.IS_READ};

    private final DatabaseDriver databaseDriver;
    private final SessionRepository sessionRepository;

    public NotificationDAO(Context context) {
        this.databaseDriver = DatabaseDriver.getInstance(context);
        this.sessionRepository = new SessionRepository(context);
    }

    @Override
    public List<Notification> getAllNotifications() {
        List<Notification> notifications = new ArrayList<>();
        try (Cursor cursor = databaseDriver.getReadableDatabase().query(Notifications.TABLE, notificationColumns,
                Notifications.USER_ID + " = ?", new String[]{sessionRepository.getUserId()}, null, null, Notifications.ID + " DESC")) {
            while (cursor.moveToNext()) {
                notifications.add(new Notification(cursor.getString(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3) == 1));
            }
        }
        return notifications;
    }

    @Override
    public void markAsRead(String id) {
        ContentValues values = new ContentValues();
        values.put(Notifications.IS_READ, 1);
        databaseDriver.getWritableDatabase().update(Notifications.TABLE, values, Notifications.ID + " = ?", new String[]{id});
    }

    @Override
    public void deleteNotification(String id) {
        databaseDriver.getWritableDatabase().delete(Notifications.TABLE, Notifications.ID + " = ?", new String[]{id});
    }
}
