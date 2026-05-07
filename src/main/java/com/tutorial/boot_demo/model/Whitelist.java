package com.tutorial.boot_demo.model;
import jakarta.persistence.*;

@Entity
@Table(name = "whitelist",schema = "xlevon")
public class Whitelist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 30, nullable = false)
    private String content;

    // Constructors
    public Whitelist() {}

    public Whitelist(String content) {
        this.content = content;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
