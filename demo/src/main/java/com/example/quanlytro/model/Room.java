package com.example.quanlytro.model;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private String id;
    private String title;
    private String district;
    private String address;
    private double price;
    private int area;
    private int floor;
    private boolean available;
    private List<String> images = new ArrayList<>();
    private List<String> amenities = new ArrayList<>();
    private String description;
    private Contact contact = new Contact();

    public Room() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getArea() {
        return area;
    }

    public void setArea(int area) {
        this.area = area;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images != null ? images : new ArrayList<>();
    }

    public List<String> getAmenities() {
        return amenities;
    }

    public void setAmenities(List<String> amenities) {
        this.amenities = amenities != null ? amenities : new ArrayList<>();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Contact getContact() {
        return contact;
    }

    public void setContact(Contact contact) {
        this.contact = contact != null ? contact : new Contact();
    }

    /** Sao chép nông cho form sửa (tránh chỉnh trực tiếp bản trong bảng). */
    public Room copy() {
        Room r = new Room();
        r.setId(id);
        r.setTitle(title);
        r.setDistrict(district);
        r.setAddress(address);
        r.setPrice(price);
        r.setArea(area);
        r.setFloor(floor);
        r.setAvailable(available);
        r.setImages(new ArrayList<>(images));
        r.setAmenities(new ArrayList<>(amenities));
        r.setDescription(description);
        r.setContact(new Contact(contact.getPhone(), contact.getZalo()));
        return r;
    }

    public void applyFrom(Room other) {
        setId(other.getId());
        setTitle(other.getTitle());
        setDistrict(other.getDistrict());
        setAddress(other.getAddress());
        setPrice(other.getPrice());
        setArea(other.getArea());
        setFloor(other.getFloor());
        setAvailable(other.isAvailable());
        setImages(new ArrayList<>(other.getImages()));
        setAmenities(new ArrayList<>(other.getAmenities()));
        setDescription(other.getDescription());
        setContact(new Contact(other.getContact().getPhone(), other.getContact().getZalo()));
    }
}
