package mindflips;

public class Player {

    protected int idUser;
    protected String username;
    protected String password;
    protected String role;
    protected int totalScore;
    protected int totalGames;

    public Player(int idUser, String username, String password, String role) {
        this.idUser     = idUser;
        this.username   = username;
        this.password   = password;
        this.role       = role;
        this.totalScore = 0;
        this.totalGames = 0;
    }

    public boolean isAdmin() {
        return "admin".equals(this.role);
    }

    // Getters
    public int    getIdUser()    { return idUser; }
    public String getUsername()  { return username; }
    public String getPassword()  { return password; }
    public String getRole()      { return role; }
    public int    getTotalScore(){ return totalScore; }
    public int    getTotalGames(){ return totalGames; }

    // Setters
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }

    @Override
    public String toString() {
        return "Player{id=" + idUser + ", username='" + username + "', role='" + role + "'}";
    }
}
