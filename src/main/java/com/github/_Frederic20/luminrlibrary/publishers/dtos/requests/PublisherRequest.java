package com.github._Frederic20.luminrlibrary.publishers.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublisherRequest {

    @NotBlank(message = "Publisher name is required")
    private String name;

    @NotBlank(message = "Publisher code is required")
    private String code;

    private String address;
}
