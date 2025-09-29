package com.project.FoSquare.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ResponseRandomPostDTO {
    private String krName;
    private String enName;
    private List<ReadPostDTO> posts;
}