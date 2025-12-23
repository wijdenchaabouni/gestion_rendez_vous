package com.example.gestion_rendez_vous;
public class Doctor {
    private int id;
    private String name;
    private String specialty;
    private String phone;
    public Doctor() {}
    public Doctor(int id, String name, String specialty, String phone) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.phone = phone;
    }
    @Override
    public String toString() {
        return this.name + " (" + this.specialty + ")";
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}