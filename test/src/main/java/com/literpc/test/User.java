package com.literpc.test;

import java.io.Serializable;

public class User implements Serializable {
    private long id;


    public User(long id,String name ) {
        this.name = name;
        this.id = id;
    }

    private String name;

    public User(long id) {
        this.id = id;
    }

    public User() {

    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
