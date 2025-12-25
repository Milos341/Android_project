
package milos.markovic;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class Session {
    private String mDate;
    private String mName;
    private String mDescription;
    private String mEndOfVotingTime;

    public Session(String mDate, String mName, String mDescription, String mEndOfVotingTime) {
        this.mDate = mDate;
        this.mName = mName;
        this.mDescription = mDescription;
        this.mEndOfVotingTime = mEndOfVotingTime;
    }

    public String getmDate() {
        return mDate;
    }

    public void setmDate(String mDate) {
        this.mDate = mDate;
    }

    public String getmName() {
        return mName;
    }

    public void setmName(String mName) {
        this.mName = mName;
    }

    public String getmDescription() {
        return mDescription;
    }

    public void setmDescription(String mDescription) {
        this.mDescription = mDescription;
    }

    public String getmEndOfVotingTime() {
        return mEndOfVotingTime;
    }

    public void setmEndOfVotingTime(String mEndOfVotingTime) {
        this.mEndOfVotingTime = mEndOfVotingTime;
    }

    @Override
    public String toString() {
        return mName; // Vraća ime sesije za prikaz u ArrayAdapter
    }

public long getEndOfVotingMillis() {
    try {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        // 👇 Dodaj ovo ako ti je endOfVotingTime spremljen kao UTC u bazi
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        Date date = sdf.parse(mEndOfVotingTime);
        return date != null ? date.getTime() : -1;
    } catch (Exception e) {
        e.printStackTrace();
        return -1;
    }
}

}
