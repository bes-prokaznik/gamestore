package ru.gamestore.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewForm {
    private int rating;

    private String comment;
}
