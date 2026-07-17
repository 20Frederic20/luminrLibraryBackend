package com.github._Frederic20.luminrlibrary.publishers.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublisherResponse {
    private UUID id;
    private String name;
    private String code;
    private String address;
}
