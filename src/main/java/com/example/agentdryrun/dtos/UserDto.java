package com.example.agentdryrun.dtos;

import com.example.agentdryrun.entity.Role;
import com.fasterxml.jackson.annotation.JsonProperty;

public class UserDto {
    @JsonProperty("user_id")
    private int id;

    private String name;
    private String email;
    private Role role;

    public UserDto(int id, String name, String email, Role role){
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public int getId(){return this.id;}

    public String getName(){return this.name;}

    public String getEmail(){return this.email;}

    public Role getRole(){return this.role;}
}
