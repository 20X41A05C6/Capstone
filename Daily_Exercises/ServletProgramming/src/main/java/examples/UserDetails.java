package examples;


import java.io.Serializable;

public class UserDetails implements Serializable {

    private String username;
    private String phone;

    public UserDetails() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) throws Exception {
        if (phone == null || phone.length() < 10) {
            throw new Exception("Phone number must be at least 10 digits");
        }
        this.phone = phone;
    }
}