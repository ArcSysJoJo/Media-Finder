package uga.group2.cs6370.dtos;

public record RegisterRequest(
    String username, 
    String password, 
    String passwordRepeat, 
    String firstName, 
    String lastName
) {}
