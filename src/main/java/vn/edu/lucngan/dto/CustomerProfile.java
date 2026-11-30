package vn.edu.lucngan.dto;

import vn.edu.lucngan.entity.SessionSlot;

public record CustomerProfile(
        long id,
        String name,
        String email,
        String phone,
        String role,
        boolean enabled,
        SessionSlot preferredSlot,
        boolean defaultPrivate,
        String defaultNote
) {
    public CustomerProfileForm toForm() {
        return CustomerProfileForm.fromProfile(this);
    }
}
