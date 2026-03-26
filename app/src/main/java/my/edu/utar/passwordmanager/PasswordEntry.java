package my.edu.utar.passwordmanager;

public class PasswordEntry {
    private int id;
    private String siteName;
    private String username;
    private String password;
    private String note;
    private int favorite;

    public PasswordEntry() {
    }

    public PasswordEntry(int id, String siteName, String username, String password, String note, int favorite) {
        this.id = id;
        this.siteName = siteName;
        this.username = username;
        this.password = password;
        this.note = note;
        this.favorite = favorite;
    }

    public PasswordEntry(String siteName, String username, String password, String note, int favorite) {
        this.siteName = siteName;
        this.username = username;
        this.password = password;
        this.note = note;
        this.favorite = favorite;
    }

    public int getId() {
        return id;
    }

    public String getSiteName() {
        return siteName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNote() {
        return note;
    }

    public int getFavorite() {
        return favorite;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public void setFavorite(int favorite) {
        this.favorite = favorite;
    }
}