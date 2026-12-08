package uga.group2.cs6370.dtos;

// password is optional: leave it empty to keep the current one.
// currentPassword is only needed when changing the password.
public record ProfileRequest(String firstName, String lastName, String currentPassword, String password) {}
