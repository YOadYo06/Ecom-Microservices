package com.YOadYo.user.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name="user_addresses")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UserAddress extends BaseEntity<Long>{
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id", nullable=false)
    private User user;

    @Size(max=255, message = "City Must not exceed 255 chars")
    @NotBlank(message = "City is required")
    private String city;

    @Size(max=100, message = "Street Must not exceed 100 chars")
    @NotBlank(message = "Street is required")
    private String street;

    @Size(max=100, message = "State Must not exceed 100 chars")
    @NotBlank(message = "State is required")
    private String State;

    @Size(max=20, message = "Postal Must not exceed 20 chars")
    @NotBlank(message = "Postal code is required")
    private String postalCode;

    @Size(max=100, message = "Country Must not exceed 100 chars")
    @NotBlank(message = "Country is required")
    private String country;

    @Builder.Default
    private boolean isDefault = false;
}
