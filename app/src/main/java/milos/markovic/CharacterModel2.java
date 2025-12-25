package milos.markovic;


import java.util.Date;

public class CharacterModel2 {

    private String session;
    private Date date;
    private String stanje;

    public CharacterModel2(String session, Date date, String stanje) {
        this.session = session;
        this.date = date;
        this.stanje = stanje;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getSession() {
        return session;
    }

    public void setSession(String session) {
        this.session = session;
    }

    public String getStanje() {
        return stanje;
    }

    public void setStanje(String stanje) {
        this.stanje = stanje;
    }
}

