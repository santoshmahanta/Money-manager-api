package com.santosh.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class RecentTransactionDTO {

    private Long id;
    private Long profileId;
    private String icon;
    private String name;
    private BigDecimal amount;
    private LocalDate date;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String type;

    // No-args constructor
    public RecentTransactionDTO() {
    }

    // All-args constructor
    public RecentTransactionDTO(Long id, Long profileId, String icon, String name,
                                BigDecimal amount, LocalDate date, LocalDateTime createdAt,
                                LocalDateTime updatedAt, String type) {
        this.id = id;
        this.profileId = profileId;
        this.icon = icon;
        this.name = name;
        this.amount = amount;
        this.date = date;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.type = type;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProfileId() {
        return profileId;
    }

    public void setProfileId(Long profileId) {
        this.profileId = profileId;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    // Builder pattern manually
    public static class Builder {
        private Long id;
        private Long profileId;
        private String icon;
        private String name;
        private BigDecimal amount;
        private LocalDate date;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private String type;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder profileId(Long profileId) { this.profileId = profileId; return this; }
        public Builder icon(String icon) { this.icon = icon; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder date(LocalDate date) { this.date = date; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public Builder type(String type) { this.type = type; return this; }

        public RecentTransactionDTO build() {
            return new RecentTransactionDTO(id, profileId, icon, name, amount, date, createdAt, updatedAt, type);
        }
    }
}
