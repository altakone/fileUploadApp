package com.file_upload.fileApp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @NotBlank
    @Size(min = 3, max = 30)
    @Column(name = "username", nullable = false, unique = true, length = 30)
    private String username;

    // Holds the BCrypt hash; the rules for the raw password are in RegisterRequest
    @NotBlank
    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY)
    private List<File> files;

    @OneToOne(mappedBy = "bearer", fetch = FetchType.LAZY)
    private Token token;

    public void addFile(File file){
        if(files == null){
            files = new ArrayList<File>();
        }
        files.add(file);
    }

    public File removeFile(File file){
        if(files == null){
            return null;
        }
        if(!(files.contains(file))){
                return null;
        }

        files.remove(file);
        return file;

    }

    public User(String username, String password, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.username = username;
        this.password = password;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


}
