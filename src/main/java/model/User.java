package model;

public class User {
    private String userId;
    private String name;
    private String email;
    private String mobile;
    private String nid;

    public User() {}

    public User(String userId, String name, String email, String mobile, String nid) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.nid = nid;
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getNid() { return nid; }
    public void setNid(String nid) { this.nid = nid; }
}