package com.project.FoSquare.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RequestRandomPostDTO {
    private List<Integer> randomNum;
}