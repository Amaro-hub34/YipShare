package com.startupidea.yipshare.database.driver;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

import com.startupidea.yipshare.database.driver.DatabaseContract.Articles;
import com.startupidea.yipshare.database.driver.DatabaseContract.Condominiums;
import com.startupidea.yipshare.database.driver.DatabaseContract.Loans;
import com.startupidea.yipshare.database.driver.DatabaseContract.Members;
import com.startupidea.yipshare.database.driver.DatabaseContract.Notifications;
import com.startupidea.yipshare.database.driver.DatabaseContract.PendingMembers;
import com.startupidea.yipshare.database.driver.DatabaseContract.ReportEvidences;
import com.startupidea.yipshare.database.driver.DatabaseContract.Reports;
import com.startupidea.yipshare.database.driver.DatabaseContract.Reviews;
import com.startupidea.yipshare.database.driver.DatabaseContract.Units;
import com.startupidea.yipshare.database.driver.DatabaseContract.Users;
import com.startupidea.yipshare.database.repository.SessionRepository;
import com.startupidea.yipshare.util.ImageFileUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;


public class DatabaseDriver extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "yipshare.db";
    private static final int DATABASE_VERSION = 12;
    private static final String SEED_FILE = "seed.sql";
    private static final String SEED_IMAGES = "seed_images";
    private static final String IMAGE_TOKEN = "@IMG@";

    private static final String createUsers
            = "CREATE TABLE " + Users.TABLE + " ("
            + Users.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + Users.USERNAME + " TEXT NOT NULL UNIQUE,"
            + Users.EMAIL + " TEXT NOT NULL UNIQUE,"
            + Users.PHONE_NUMBER + " TEXT NOT NULL UNIQUE,"
            + Users.PASSWORD_HASH + " TEXT NOT NULL,"
            + Users.NAME + " TEXT NOT NULL,"
            + Users.PATERNAL_SURNAME + " TEXT NOT NULL,"
            + Users.MATERNAL_SURNAME + " TEXT,"
            + Users.PROFILE_PICTURE + " TEXT,"
            + Users.COMPUTED_RATING + " INTEGER NOT NULL DEFAULT 0,"
            + Users.STATE + " TEXT NOT NULL DEFAULT 'active' CHECK (" + Users.STATE + " IN ('active', 'deleted')))";

    private static final String createCondominiums
            = "CREATE TABLE " + Condominiums.TABLE + " ("
            + Condominiums.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + Condominiums.SHORT_CODE + " TEXT NOT NULL UNIQUE,"
            + Condominiums.ADMIN_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Condominiums.NAME + " TEXT NOT NULL,"
            + Condominiums.STREET + " TEXT NOT NULL,"
            + Condominiums.NEIGHBORHOOD + " TEXT NOT NULL,"
            + Condominiums.POSTAL_CODE + " TEXT NOT NULL,"
            + Condominiums.MUNICIPALITY + " TEXT NOT NULL,"
            + Condominiums.CITY + " TEXT NOT NULL,"
            + Condominiums.STATE + " TEXT NOT NULL,"
            + Condominiums.DEED + " TEXT NOT NULL,"
            + Condominiums.MINUTES + " TEXT NOT NULL,"
            + Condominiums.TAX_ID + " TEXT NOT NULL,"
            + Condominiums.IDENTIFICATION + " TEXT NOT NULL)";

    private static final String createUnits
            = "CREATE TABLE " + Units.TABLE + " ("
            + Units.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + Units.CONDOMINIUM_ID + " INTEGER NOT NULL REFERENCES " + Condominiums.TABLE + " (" + Condominiums.ID + "),"
            + Units.NAME + " TEXT NOT NULL)";

    private static final String createMembers
            = "CREATE TABLE " + Members.TABLE + " ("
            + Members.USER_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Members.CONDOMINIUM_ID + " INTEGER NOT NULL REFERENCES " + Condominiums.TABLE + " (" + Condominiums.ID + "),"
            + Members.UNIT_ID + " INTEGER NOT NULL REFERENCES " + Units.TABLE + " (" + Units.ID + "),"
            + Members.CAN_REQUEST_LOANS + " INTEGER NOT NULL DEFAULT 1,"
            + " PRIMARY KEY (" + Members.USER_ID + ", " + Members.UNIT_ID + "))";

    private static final String createPendingMembers
            = "CREATE TABLE " + PendingMembers.TABLE + " ("
            + PendingMembers.USER_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + PendingMembers.CONDOMINIUM_ID + " INTEGER NOT NULL REFERENCES " + Condominiums.TABLE + " (" + Condominiums.ID + "),"
            + PendingMembers.UNIT + " TEXT NOT NULL,"
            + PendingMembers.SUGGESTED_UNIT_ID + " INTEGER REFERENCES " + Units.TABLE + " (" + Units.ID + "),"
            + " PRIMARY KEY (" + PendingMembers.USER_ID + ", " + PendingMembers.CONDOMINIUM_ID + "))";

    private static final String createArticles
            = "CREATE TABLE " + Articles.TABLE + " ("
            + Articles.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + Articles.CONDOMINIUM_ID + " INTEGER NOT NULL REFERENCES " + Condominiums.TABLE + " (" + Condominiums.ID + "),"
            + Articles.LENDING_USER + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Articles.NAME + " TEXT NOT NULL,"
            + Articles.CATEGORY + " INTEGER NOT NULL,"
            + Articles.DESCRIPTION + " TEXT NOT NULL,"
            + Articles.PHYSICAL_CONDITION + " INTEGER NOT NULL,"
            + Articles.IMAGE + " TEXT,"
            + Articles.LOAN_DURATIONS + " TEXT NOT NULL,"
            + Articles.AVAILABILITY + " TEXT NOT NULL DEFAULT 'AVAILABLE',"
            + Articles.DELETED + " INTEGER NOT NULL DEFAULT 0)";

    private static final String createLoans
            = "CREATE TABLE " + Loans.TABLE + " ("
            + Loans.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + Loans.ARTICLE_ID + " INTEGER NOT NULL REFERENCES " + Articles.TABLE + " (" + Articles.ID + "),"
            + Loans.LENDER_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Loans.USER_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Loans.REQUEST_TEXT + " TEXT NOT NULL,"
            + Loans.DAYS + " INTEGER NOT NULL,"
            + Loans.STATE + " TEXT NOT NULL DEFAULT 'PENDING',"
            + Loans.CODE + " TEXT,"
            + Loans.START_TIME + " TEXT,"
            + Loans.RETURN_TIME + " TEXT)";

    private static final String createReviews
            = "CREATE TABLE " + Reviews.TABLE + " ("
            + Reviews.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + Reviews.LOAN_ID + " INTEGER NOT NULL REFERENCES " + Loans.TABLE + " (" + Loans.ID + "),"
            + Reviews.AUTHOR_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Reviews.USER_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Reviews.REVIEW_TEXT + " TEXT NOT NULL,"
            + Reviews.RATING + " INTEGER NOT NULL CHECK (" + Reviews.RATING + " BETWEEN 1 AND 50),"
            + " UNIQUE (" + Reviews.LOAN_ID + ", " + Reviews.AUTHOR_ID + "))";

    private static final String createReports
            = "CREATE TABLE " + Reports.TABLE + " ("
            + Reports.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + Reports.LOAN_ID + " INTEGER NOT NULL REFERENCES " + Loans.TABLE + " (" + Loans.ID + "),"
            + Reports.AUTHOR_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Reports.USER_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Reports.REPORT_TEXT + " TEXT NOT NULL,"
            + Reports.STATE + " TEXT NOT NULL DEFAULT 'PENDING',"
            + " UNIQUE (" + Reports.LOAN_ID + ", " + Reports.AUTHOR_ID + "))";

    private static final String createReportEvidences
            = "CREATE TABLE " + ReportEvidences.TABLE + " ("
            + ReportEvidences.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + ReportEvidences.REPORT_ID + " INTEGER NOT NULL REFERENCES " + Reports.TABLE + " (" + Reports.ID + "),"
            + ReportEvidences.IMAGE + " TEXT NOT NULL)";

    private static final String createNotifications
            = "CREATE TABLE " + Notifications.TABLE + " ("
            + Notifications.ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + Notifications.USER_ID + " INTEGER NOT NULL REFERENCES " + Users.TABLE + " (" + Users.ID + "),"
            + Notifications.HEADER + " TEXT NOT NULL,"
            + Notifications.BODY + " TEXT NOT NULL,"
            + Notifications.IS_READ + " INTEGER NOT NULL DEFAULT 0)";

    private static DatabaseDriver instance;

    private final Context context;

    private DatabaseDriver(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context.getApplicationContext();
    }

    public static synchronized DatabaseDriver getInstance(Context context) {
        if (instance == null) instance = new DatabaseDriver(context);
        return instance;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(createUsers);
        db.execSQL(createCondominiums);
        db.execSQL(createUnits);
        db.execSQL(createMembers);
        db.execSQL(createPendingMembers);
        db.execSQL(createArticles);
        db.execSQL(createLoans);
        db.execSQL(createReviews);
        db.execSQL(createReports);
        db.execSQL(createReportEvidences);
        db.execSQL(createNotifications);
        loadSeed(db);
        new SessionRepository(context).deleteSession();
    }

    private void loadSeed(SQLiteDatabase db) {
        File imagesFolder = ImageFileUtil.folder(context);
        String imagesUri = Uri.fromFile(imagesFolder).toString();
        try {
            copySeedImages(imagesFolder);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    context.getAssets().open(SEED_FILE), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.isEmpty()) db.execSQL(line.replace(IMAGE_TOKEN, imagesUri));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Seed data could not be loaded", e);
        }
    }

    private void copySeedImages(File imagesFolder) throws IOException {
        String[] names = context.getAssets().list(SEED_IMAGES);
        if (names == null) return;
        if (!imagesFolder.isDirectory() && !imagesFolder.mkdirs()) throw new IOException("Images folder could not be created");
        byte[] buffer = new byte[8192];
        for (String name : names) {
            try (InputStream input = context.getAssets().open(SEED_IMAGES + "/" + name);
                 OutputStream output = new FileOutputStream(new File(imagesFolder, name))) {
                int read;
                while ((read = input.read(buffer)) != -1) output.write(buffer, 0, read);
            }
        }
    }

    /*
     * Pruebas: las versiones 1 a 12 solo se usaron en desarrollo, por eso aquí se borran
     * todas las tablas y se vuelven a crear. Se pierden los datos de prueba.
     * Producción: cuando la app se publique, cambiar esto por ALTER TABLE por versión
     * (if (oldVersion < N) ...) para no borrar los datos de los usuarios.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try (Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type = 'table'"
                + " AND name NOT LIKE 'sqlite_%' AND name <> 'android_metadata' ORDER BY rowid DESC", null)) {
            while (cursor.moveToNext()) db.execSQL("DROP TABLE IF EXISTS " + cursor.getString(0));
        }
        onCreate(db);
    }

    public void createNotification(String userId, String header, String body) {
        ContentValues values = new ContentValues();
        values.put(Notifications.USER_ID, userId);
        values.put(Notifications.HEADER, header);
        values.put(Notifications.BODY, body);
        getWritableDatabase().insertOrThrow(Notifications.TABLE, null, values);
    }
}
