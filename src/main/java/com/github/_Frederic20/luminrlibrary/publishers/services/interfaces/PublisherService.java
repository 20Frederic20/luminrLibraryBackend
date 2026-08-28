package com.github._Frederic20.luminrlibrary.publishers.services.interfaces;

import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import com.github._Frederic20.luminrlibrary.publishers.dtos.requests.PublisherRequest;
import com.github._Frederic20.luminrlibrary.publishers.dtos.responses.PublisherResponse;

import java.util.UUID;

public interface PublisherService {
    PageResponseDTO<PublisherResponse> getAllPublishers(PageRequestDTO pageRequest);
    PublisherResponse getPublisherById(UUID id);
    PublisherResponse createPublisher(PublisherRequest request);
    PublisherResponse updatePublisher(UUID id, PublisherRequest request);
    void softDeletePublisher(UUID id);
}
