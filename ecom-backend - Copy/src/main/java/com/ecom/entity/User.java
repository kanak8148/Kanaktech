package com.ecom.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    public static final long ROLE_ADMIN = 1L;
    public static final long ROLE_CUSTOMER = 2L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // BCrypt hash save hota hai (60 chars), isliye length 100
    @Column(nullable = false, length = 100)
    private String password;

    @Column(length = 15)
    private String mobile;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    // 0 = OTP verify nahi hua, 1 = active
    @Column(name = "isActive", nullable = false)
    private Integer isActive = 0;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "modified_by", length = 50)
    private String modifiedBy;

    @Column(name = "created_datetime")
    private LocalDateTime createdDatetime;

    @Column(name = "modified_datetime")
    private LocalDateTime modifiedDatetime;

    @PrePersist
    void onCreate() {
        createdDatetime = LocalDateTime.now();
        modifiedDatetime = createdDatetime;
        if (createdBy == null) {
            createdBy = "system";
        }
        if (modifiedBy == null) {
            modifiedBy = createdBy;
        }
    }

    @PreUpdate
    void onUpdate() {
        modifiedDatetime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }

    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getModifiedBy() { return modifiedBy; }
    public void setModifiedBy(String modifiedBy) { this.modifiedBy = modifiedBy; }

    public LocalDateTime getCreatedDatetime() { return createdDatetime; }
    public void setCreatedDatetime(LocalDateTime createdDatetime) { this.createdDatetime = createdDatetime; }

    public LocalDateTime getModifiedDatetime() { return modifiedDatetime; }
    public void setModifiedDatetime(LocalDateTime modifiedDatetime) { this.modifiedDatetime = modifiedDatetime; }
}
