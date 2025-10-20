public class User {
    private String id;
    private String username;
    private String password;
    private String role;

    public User(String id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getId(){ return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }

    public void setUsername(String u){ this.username = u; }
    public void setPassword(String p){ this.password = p; }
    public void setRole(String r){ this.role = r; }

    public String getDetails(){
        return "Role: " + role;
    }
}