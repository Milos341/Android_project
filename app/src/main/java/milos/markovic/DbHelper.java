
package milos.markovic;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class DbHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "decideIT3.db";
    public static final int DATABASE_VERSION = 1;

    // tabela USER
    public static final String TABLE_NAME = "USERS";
    public static final String COLUMN_ID = "Id";
    public static final String COLUMN_NAME = "Name";
    public static final String COLUMN_SURNAME = "Surname";
    public static final String COLUMN_USERNAME = "Username";
    public static final String COLUMN_PASSWORD = "Password";
    public static final String COLUMN_ROLE = "Role";

    // tabela SESSION
    public static final String TABLE_NAME_S = "SESSION";
    public static final String COLUMN_ID_S = "SessionId";
    public static final String COLUMN_DATE_S = "SessionDate";
    public static final String COLUMN_NAME_S = "SessionName";
    public static final String COLUMN_DESCRIPTION_S = "SessionDescription";
    public static final String COLUMN_EOVT_S = "EndOfVotingTime";

    // tabela VOTES
    public static final String TABLE_NAME_V = "VOTES";
    public static final String COLUMN_ID_V = "VotesId";
    public static final String COLUMN_NUMBER_OF_YES_VOTES = "YesVotes";
    public static final String COLUMN_NUMBER_OF_NO_VOTES = "NoVotes";
    public static final String COLUMN_NUMBER_OF_ABSTAIN_VOTES = "AbstainVotes";
    public static final String COLUMN_SESSION_NAME = "VotesSessionName";
    public static final String COLUMN_SESSION_DATE = "VotesSessionDate";

    // FORMATI DATUMA zbog pucanja aplikacije
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private static final SimpleDateFormat DATE_TIME_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
    private static final SimpleDateFormat SERVER_DATE_TIME_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());

    static {
        SERVER_DATE_TIME_FORMAT.setTimeZone(TimeZone.getTimeZone("UTC"));
        //DATE_TIME_FORMAT.setTimeZone(TimeZone.getTimeZone("UTC"));//ovo sam dodao
    }

    public static String normalizeDate(String input) {
        try {
            // parsiranje yyyy-MM-dd
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            try {
                return inputFormat.format(inputFormat.parse(input));
            } catch (Exception e) {
                // Ako ne uspije probam za format dd/MM/yyyy
                inputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(inputFormat.parse(input));
            }
        } catch (Exception e) {
            Log.e("DbHelper", "Error normalizing date: " + input, e);
            return input; // vrati original ako parsiranje ne uspije
        }
    }


//  Normalizacija za čuvanje u bazi (uvek u UTC)
public static String normalizeDateTime(String input) {
    try {
        // Ako dobijaš ISO string sa servera i želiš da ga čuvaš lokalno:
        Date parsed = SERVER_DATE_TIME_FORMAT.parse(input);

        SimpleDateFormat localFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        localFormat.setTimeZone(TimeZone.getDefault());
        return localFormat.format(parsed);
    } catch (Exception e) {
        try {
            SimpleDateFormat localFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            localFormat.setTimeZone(TimeZone.getDefault());
            return localFormat.format(localFormat.parse(input));
        } catch (Exception e2) {
            return input;
        }
    }
}


    public static String toLocalDateTime(String utcString) {
        return utcString;
    }




    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_SURNAME + " TEXT, " +
                COLUMN_USERNAME + " TEXT UNIQUE, " +   // jedinstveno
                COLUMN_PASSWORD + " TEXT, " +
                COLUMN_ROLE + " TEXT)"
        );

        db.execSQL("CREATE TABLE " + TABLE_NAME_S + "(" +
                COLUMN_ID_S + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_DATE_S + " TEXT, " +
                COLUMN_NAME_S + " TEXT, " +
                COLUMN_DESCRIPTION_S + " TEXT, " +
                COLUMN_EOVT_S + " TEXT, " +
                "UNIQUE(" + COLUMN_DATE_S + "," + COLUMN_NAME_S + ") ON CONFLICT IGNORE" + ")"
        );
        // ON CONFLICT IGNORE - odbacuje red ali aplikacija ne prestaje sa radom
        // ON CONFLICT FAIL - odbacuje red i zaustavlja aplikaciju

        db.execSQL("CREATE TABLE " + TABLE_NAME_V + "(" +
                COLUMN_ID_V + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NUMBER_OF_YES_VOTES + " INTEGER DEFAULT 0, " +
                COLUMN_NUMBER_OF_NO_VOTES + " INTEGER DEFAULT 0, " +
                COLUMN_NUMBER_OF_ABSTAIN_VOTES + " INTEGER DEFAULT 0, " +
                COLUMN_SESSION_NAME + " TEXT, " +
                COLUMN_SESSION_DATE + " TEXT, " +
                "UNIQUE(" + COLUMN_SESSION_NAME + "," + COLUMN_SESSION_DATE + ") ON CONFLICT IGNORE" + ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME_S);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME_V);
        onCreate(db);
    }

    // dio za USERS
    public void insert(User user){
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, user.getmName());
        values.put(COLUMN_SURNAME, user.getmSurname());
        values.put(COLUMN_USERNAME, user.getmUsername());
        values.put(COLUMN_PASSWORD, user.getmPassword());
        values.put(COLUMN_ROLE, user.getmRole());

        db.insert(TABLE_NAME, null, values);

        //db.close();
    }

    public User[] readStudents() {
        // otvaramo bazu u režimu za čitanje
        SQLiteDatabase db = getReadableDatabase();

        // selection i selectionArgs definišu WHERE klauzulu
        String selection = "Role = ?";
        String[] selectionArgs = {"Student"};

        // query samo redove gde je Role = "Student"
        Cursor cursor = db.query(
                TABLE_NAME,    // tabela
                null,          // sve kolone
                selection,     // WHERE klauzula
                selectionArgs, // vrednosti za ?
                null,          // groupBy
                null,          // having
                null           // orderBy
        );

        if(cursor.getCount() <= 0){ // ako je kursor prazan
        cursor.close();
        db.close();
        return null;
    }

    User[] users = new User[cursor.getCount()];

    int i = 0;
    for(cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()){
        users[i++] = createUser(cursor);
    }

    cursor.close();
    db.close();
    return users;
}

    private User createUser(Cursor cursor){
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
        String surname = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SURNAME));
        String username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME));
        String password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));
        String role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE));

        return new User(name, surname, username, password, role);
    }

    public boolean deleteStudent(String username){
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(TABLE_NAME, COLUMN_USERNAME + "=?", new String[]{username});

        //db.close();

        return result > 0;
    }

    private String hashPassword(String password) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            // konvertovanje sifre u niz bajtova
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            // konvertovanje bajtova u heksadekadni format
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                // konvertuje u heksadekadni string
                String hex = Integer.toHexString(0xff & b);
                if(hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean registerUser(User user){
        SQLiteDatabase db = getWritableDatabase();

        // proveri da li postoji vec username
        Cursor cursor = db.query(TABLE_NAME,
                null,
                COLUMN_USERNAME + "=?",
                new String[]{user.getmUsername()},
                null, null, null);

        if(cursor.moveToFirst()){
            cursor.close();
            return false; // vec postoji korisnik
        }
        cursor.close();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, user.getmName());
        values.put(COLUMN_SURNAME, user.getmSurname());
        values.put(COLUMN_USERNAME, user.getmUsername());
        values.put(COLUMN_PASSWORD, hashPassword(user.getmPassword())); // čuvamo hash
        values.put(COLUMN_ROLE, user.getmRole());

        long result = db.insert(TABLE_NAME, null, values);
        //db.close();
        return result != -1;
    }

    public User loginUser(String username, String password){
        SQLiteDatabase db = getReadableDatabase();

        String hashed = hashPassword(password);

        Cursor cursor = db.query(TABLE_NAME, null,
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, hashed},
                null, null, null);

        if(cursor.moveToFirst()){
            User user = createUser(cursor);
            cursor.close();
            //db.close();
            return user;
        }
        cursor.close();
        //db.close();
        return null; // pogresni podaci
    }

    // za SESSIONS dio
    public boolean addSession(String date, String name, String description, String endOfVotingTime){
        SQLiteDatabase db = this.getWritableDatabase();
        String normalizedDate = normalizeDate(date);
        String normalizedEnd = normalizeDateTime(endOfVotingTime);

        try {
            java.util.Date sessionDate = DATE_FORMAT.parse(normalizedDate);
            java.util.Date endVote = DATE_TIME_FORMAT.parse(normalizedEnd);

            if (endVote != null && sessionDate != null && !endVote.after(sessionDate)) {
                //db.close();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE_S, normalizedDate);
        values.put(COLUMN_NAME_S, name);
        values.put(COLUMN_DESCRIPTION_S, description);
        values.put(COLUMN_EOVT_S, normalizedEnd);

        long result = -1;
        try {
            result = db.insertOrThrow(TABLE_NAME_S, null, values);
        } catch (Exception e) {
            e.printStackTrace(); // ako pokuša da doda sesiju sa istim imenom na istom datumu
        }

        //db.close();
        return  result != -1;
    }

    public List<Session> getSessionsByDate(String date) {
        List<Session> sessions = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String normalizedDate = normalizeDate(date);

        Cursor cursor = db.query(TABLE_NAME_S, null,
                COLUMN_DATE_S + "=?", new String[]{normalizedDate},
                null, null, null);

        while (cursor.moveToNext()) {
            String sDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_S));
            String sName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME_S));
            String sDesc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION_S));
            String sEnd = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EOVT_S));

            sessions.add(new Session(sDate, sName, sDesc, sEnd));
        }
        cursor.close();
        //db.close();
        return sessions;
    }

    public boolean sessionExists(String date, String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        String normalizedDate = normalizeDate(date);

        Cursor cursor = db.query(TABLE_NAME_S,
                null,
                COLUMN_DATE_S + "=? AND " + COLUMN_NAME_S + "=?",
                new String[]{normalizedDate, name},
                null, null, null);

        boolean exists = cursor.moveToFirst();
        cursor.close();
        //db.close();
        return exists;
    }

    public boolean deleteSession(int sessionId) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(TABLE_NAME_S, COLUMN_ID_S + "=?", new String[]{String.valueOf(sessionId)});

        //db.close();
        return result > 0;
    }

    public String getTimeLeft(String endOfVotingTime) {
        try {
            Log.d("DbHelper", "Calculating time left for: " + endOfVotingTime);
            String normalizedTime = normalizeDateTime(endOfVotingTime);
            Log.d("DbHelper", "Normalized time: " + normalizedTime);
            java.util.Date end = DATE_TIME_FORMAT.parse(normalizedTime);
            java.util.Date now = new java.util.Date();
            long diff = end.getTime() - now.getTime();
            if (diff <= 0) {
                Log.d("DbHelper", "Voting closed for: " + endOfVotingTime);
                return "Voting closed";
            }
            long hours = diff / (1000 * 60 * 60);
            long minutes = (diff / (1000 * 60)) % 60;
            String result = hours + "h " + minutes + "m left";
            Log.d("DbHelper", "Time left result: " + result);
            return result;
        } catch (Exception e) {
            Log.e("DbHelper", "Error calculating time left for: " + endOfVotingTime, e);
            return "";
        }
    }

    public List<Session> getAllSessions() {
        List<Session> sessions = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME_S, null, null, null, null, null, COLUMN_DATE_S + " ASC");

        while (cursor.moveToNext()) {
            String sDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_S));
            String sName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME_S));
            String sDesc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION_S));
            String sEnd = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EOVT_S));

            sessions.add(new Session(sDate, sName, sDesc, sEnd));
        }
        cursor.close();
        //db.close();

        return sessions;
    }

    public boolean isPast(String sessionDate) {

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date session = sdf.parse(sessionDate);

            //  Dobij današnji datum
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            //  Postavi session date na ponoć
            Calendar sessionCal = Calendar.getInstance();
            sessionCal.setTime(session);
            sessionCal.set(Calendar.HOUR_OF_DAY, 0);
            sessionCal.set(Calendar.MINUTE, 0);
            sessionCal.set(Calendar.SECOND, 0);
            sessionCal.set(Calendar.MILLISECOND, 0);

            //  Ako je sesija pre današnjeg datuma → true
            // ali ako je danas → false (još uvek UPCOMING)
            return sessionCal.before(today);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // za USER deo
    // inicijalizuj glasove za sesiju
    public void initVotesForSession(String sessionName, String sessionDate) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NUMBER_OF_YES_VOTES, 0);
        values.put(COLUMN_NUMBER_OF_NO_VOTES, 0);
        values.put(COLUMN_NUMBER_OF_ABSTAIN_VOTES, 0);
        values.put(COLUMN_SESSION_NAME, sessionName);
        values.put(COLUMN_SESSION_DATE, normalizeDate(sessionDate));

        db.insertWithOnConflict(TABLE_NAME_V, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        //db.close();
    }

    // dodavanje glasa
    public void addVote(String sessionName, String sessionDate, String type) {
        SQLiteDatabase db = getWritableDatabase();
        String normalizedDate = normalizeDate(sessionDate);
        initVotesForSession(sessionName, normalizedDate);

        Cursor cursor = db.query(TABLE_NAME_V,
                new String[]{columnToUpdate(type)},
                COLUMN_SESSION_NAME + "=? AND " + COLUMN_SESSION_DATE + "=?",
                new String[]{sessionName, normalizedDate},
                null, null, null);

        int current = 0;
        if (cursor.moveToFirst()) {
            current = cursor.getInt(cursor.getColumnIndexOrThrow(columnToUpdate(type)));
        }
        cursor.close();

        //Log.d("DB", "Adding vote: " + type + " for session: " + sessionName + " date: " + normalizedDate);
        //Log.d("DB", "Current votes: " + current);

        // poveća broj glasova za 1
        ContentValues values = new ContentValues();
        values.put(columnToUpdate(type), current + 1);

        db.update(TABLE_NAME_V,
                values,
                COLUMN_SESSION_NAME + "=? AND " + COLUMN_SESSION_DATE + "=?",
                new String[]{sessionName, normalizedDate}
        );

        //db.close();
    }

    private String columnToUpdate(String type) {
        switch (type) {
            case "YES": return COLUMN_NUMBER_OF_YES_VOTES;
            case "NO": return COLUMN_NUMBER_OF_NO_VOTES;
            case "ABSTAIN": return COLUMN_NUMBER_OF_ABSTAIN_VOTES;
        }
        return null;
    }

    // čitanje rezultata
    public Vote getVotesForSession(String sessionName, String sessionDate) {
        SQLiteDatabase db = getReadableDatabase();
        String normalizedDate = normalizeDate(sessionDate);

        Cursor cursor = db.query(TABLE_NAME_V, null,
                COLUMN_SESSION_NAME + "=? AND " + COLUMN_SESSION_DATE + "=?",
                new String[]{sessionName, normalizedDate}, null, null, null);

        if (cursor.moveToFirst()) {
            int yes = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NUMBER_OF_YES_VOTES));
            int no = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NUMBER_OF_NO_VOTES));
            int abstain = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NUMBER_OF_ABSTAIN_VOTES));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_NAME));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_DATE));

            cursor.close();
            //db.close();

            return new Vote(yes, no, abstain, name, date);
        }

        cursor.close();
        //db.close();

        return null;
    }
    public void clearAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM "+TABLE_NAME);
        db.execSQL("DELETE FROM "+TABLE_NAME_S);
        db.execSQL("DELETE FROM "+TABLE_NAME_V);
    }

}
