package milos.markovic;

public class Vote {
    public int mYes;
    public int mNo;
    public int mAbstain;
    public String mSessionName;
    public String mSessionDate;

    public Vote(int mYes, int mNo, int mAbstain, String mSessionName, String mSessionDate) {
        this.mYes = mYes;
        this.mNo = mNo;
        this.mAbstain = mAbstain;
        this.mSessionName = mSessionName;
        this.mSessionDate = mSessionDate;
    }

    public int getmYes() {
        return mYes;
    }

    public void setmYes(int mYes) {
        this.mYes = mYes;
    }

    public int getmNo() {
        return mNo;
    }

    public void setmNo(int mNo) {
        this.mNo = mNo;
    }

    public int getmAbstain() {
        return mAbstain;
    }

    public void setmAbstain(int mAbstain) {
        this.mAbstain = mAbstain;
    }

    public String getmSessionName() {
        return mSessionName;
    }

    public void setmSessionName(String mSessionName) {
        this.mSessionName = mSessionName;
    }

    public String getmSessionDate() {
        return mSessionDate;
    }

    public void setmSessionDate(String mSessionDate) {
        this.mSessionDate = mSessionDate;
    }
}
