package com.adso.inktrack.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class Client extends AbstractEntity {

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false)
    private Boolean onCredit = false;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal debt = BigDecimal.ZERO;

    public Client() {}

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public Boolean getOnCredit() { return onCredit; }
    public void setOnCredit(Boolean onCredit) { this.onCredit = onCredit; }

    public BigDecimal getDebt() { return debt; }
    public void setDebt(BigDecimal debt) { this.debt = debt; }

    // Business Logic: Add debt
    public void addDebt(BigDecimal amount) {
        this.debt = this.debt.add(amount);
        this.onCredit = true;
    }

    // Business Logic: Pay debt
    public void payDebt(BigDecimal amount) {
        this.debt = this.debt.subtract(amount);
        if (this.debt.compareTo(BigDecimal.ZERO) <= 0) {
            this.debt = BigDecimal.ZERO;
            this.onCredit = false;
        }
    }
}
