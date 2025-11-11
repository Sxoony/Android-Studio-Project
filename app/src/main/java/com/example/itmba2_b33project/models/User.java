package com.example.itmba2_b33project.models;

public class User {
private int id;
    private String fullName;
    private String password;
    private String email;

public User (int Id, String Name, String Email,String Password ){
    id=Id;
    this.fullName=Name;
    this.email=Email;
    this.password=Password;


}

//getter
    public int getID(){return id;}
    public String getFullName(){return fullName;}
    public String getPassword(){return password;}
    public String getEmail(){return email;}

    public void SetID(int Id){
        id = Id;}
    public void SetName(String fullName){this.fullName = fullName;}
    public void SetEmail(String email){this.email=email;}
    public void SetPassword(String password){this.password=password;}

    public static boolean isValidEmail(String email) {
        return email != null && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6; // minimum 6 chars
    }

    public static boolean isValidFullName(String fullName) {
        return fullName != null && fullName.trim().matches("[A-Za-z ]+");
    }
}
