package milos.markovic;


import android.graphics.drawable.Drawable;

public class CharacterModel {
    private Drawable image;
    private String imePrezime;
    private String brIndeksa;

    private String username;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public CharacterModel(Drawable image, String imePrezime, String brIndeksa, String username) {
        this.image = image;
        this.imePrezime = imePrezime;
        this.brIndeksa = brIndeksa;
        this.username = username;
    }

    public Drawable getImage() {
        return image;
    }

    public void setImage(Drawable image) {
        this.image = image;
    }

    public String getImePrezime() {
        return imePrezime;
    }

    public void setImePrezime(String imePrezime) {
        this.imePrezime = imePrezime;
    }

    public String getBrIndeksa() {
        return brIndeksa;
    }

    public void setBrIndeksa(String brIndeksa) {
        this.brIndeksa = brIndeksa;
    }
}
