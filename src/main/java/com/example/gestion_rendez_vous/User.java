package com.example.gestion_rendez_vous;

public class User {
    private int id;
    private String name;
    private String email;
    private String password;
    private String userType;
    private int age;
    private String healthStatus;

    // Constructeur par défaut
    public User() {
    }

    // NOUVEAU CONSTRUCTEUR REQUIS par DatabaseHelper.getAllPatientsWithNextAppointment()
    public User(int id, String name, String email, String userType) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.userType = userType;
    }

    // Constructeur pour l'enregistrement ou la connexion (sans ID)
    public User(String name, String email, String password, String userType) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.userType = userType;
    }

    // Constructeur complet
    public User(int id, String name, String email, String password, String userType, int age, String healthStatus) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.userType = userType;
        this.age = age;
        this.healthStatus = healthStatus;
    }

    // Getters et Setters (Vérifiez qu'ils correspondent à vos besoins)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
}