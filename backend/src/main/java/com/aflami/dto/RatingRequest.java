package com.aflami.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * Corps attendu pour POST /api/films/{filmId}/ratings.
 */
@Getter
@Setter
public class RatingRequest {

    @NotNull
    private Long customerId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer score;
}
