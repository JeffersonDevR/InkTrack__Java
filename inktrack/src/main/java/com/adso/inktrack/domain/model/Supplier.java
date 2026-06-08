package com.adso.inktrack.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;

@Entity
public class Supplier extends AbstractEntity {
    
    private String name;
    private String company;
    private String email;
    private String phone;
    private String address;
    private Boolean active = true;
    private String nit;
    private String visitingDay;

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL)
    private List<Order> orderHistory = new ArrayList<>();

    public Supplier() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public String getNit() { return nit; }
    public void setNit(String nit) { this.nit = nit; }

    public String getVisitingDay() { return visitingDay; }
    public void setVisitingDay(String visitingDay) { this.visitingDay = visitingDay; }

    public List<Order> getOrderHistory() { return orderHistory; }
    public void setOrderHistory(List<Order> orderHistory) { this.orderHistory = orderHistory; }

    public void addOrder(Order order) {
        this.orderHistory.add(order);
        order.setSupplier(this);
    }
}
