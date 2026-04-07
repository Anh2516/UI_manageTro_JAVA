package com.example.quanlytro.model;

public class Contact {
    private String phone;
    private String zalo;

    public Contact() {}

    public Contact(String phone, String zalo) {
        this.phone = phone;
        this.zalo = zalo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getZalo() {
        return zalo;
    }

    public void setZalo(String zalo) {
        this.zalo = zalo;
    }
}
