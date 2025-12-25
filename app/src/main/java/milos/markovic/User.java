package milos.markovic;

public class User {
    public String mName;
    public String mSurname;
    public String mUsername;
    public String mPassword;
    public String mRole;
    public String mId;

    public User(String mName, String mSurname, String mUsername, String mPassword, String mRole) {
        this.mName = mName;
        this.mSurname = mSurname;
        this.mUsername = mUsername;
        this.mPassword = mPassword;
        this.mRole = mRole;
    }

    public String getmName() {
        return mName;
    }

    public void setmName(String mName) {
        this.mName = mName;
    }

    public String getmSurname() {
        return mSurname;
    }

    public void setmSurname(String mSurname) {
        this.mSurname = mSurname;
    }

    public String getmUsername() {
        return mUsername;
    }

    public void setmUsername(String mUsername) {
        this.mUsername = mUsername;
    }

    public String getmPassword() {
        return mPassword;
    }

    public void setmPassword(String mPassword) {
        this.mPassword = mPassword;
    }

    public String getmRole() {
        return mRole;
    }

    public void setmRole(String mRole) {
        this.mRole = mRole;
    }

    public String getmId() {
        return mId;
    }

    public void setmId(String mId) {
        this.mId = mId;
    }
}
