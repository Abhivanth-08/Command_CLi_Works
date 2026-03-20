package model;

public class Admin extends User{

    public Admin(){
        this.role = "ADMIN";
    }

    public Admin(String email, String password, String name) {
        super(email, password, name, "ADMIN");
    }

}