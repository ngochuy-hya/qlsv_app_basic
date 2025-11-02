package com.example.API.DTO.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateClassRequest {
    private String programName;
    private String programDescription;
    private String programDuration;

    private String className;
    private Integer teacherId; // có thể null
    private List<Integer> studentIds; // danh sách học sinh đã chọn

    private String startDate; // định dạng yyyy-MM-dd
}
