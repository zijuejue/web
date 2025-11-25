package com.example.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LearningHistory {
    private Long userId;
    private Date historyTime;
    private String courseName;
    private String algorithmName;
}