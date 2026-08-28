package com.github._Frederic20.luminrlibrary.publishers.services.implementations;

import com.github._Frederic20.luminrlibrary.common.exceptions.ResourceNotFoundException;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import com.github._Frederic20.luminrlibrary.publishers.dtos.requests.PublisherRequest;
import com.github._Frederic20.luminrlibrary.publishers.dtos.responses.PublisherResponse;
import com.github._Frederic20.luminrlibrary.publishers.entities.Publisher;
import com.github._Frederic20.luminrlibrary.publishers.mappers.PublisherMapper;
import com.github._Frederic20.luminrlibrary.publishers.repositories.PublisherRepository;
import com.github._Frederic20.luminrlibrary.publishers.services.interfaces.PublisherService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PublisherServiceImpl implements PublisherService {

    private final PublisherRepository publisherRepository;
    private final PublisherMapper publisherMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PublisherResponse> getAllPublishers(PageRequestDTO pageRequest) {
        Pageable pageable = pageRequest.toPageable();
        Page<Publisher> publishersPage = publisherRepository.findAll(pageable);
        List<PublisherResponse> list = publishersPage.getContent().stream()
                .map(publisherMapper::toResponse)
                .collect(Collectors.toList());
        return PageResponseDTO.of(publishersPage, list);
    }

    @Override
    @Transactional(readOnly = true)
    public PublisherResponse getPublisherById(UUID id) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher not found with ID: " + id));
        return publisherMapper.toResponse(publisher);
    }

    @Override
    @Transactional
    public PublisherResponse createPublisher(PublisherRequest request) {
        Publisher publisher = publisherMapper.toEntity(request);
        Publisher saved = publisherRepository.save(publisher);
        return publisherMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public PublisherResponse updatePublisher(UUID id, PublisherRequest request) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher not found with ID: " + id));
        publisherMapper.updateEntity(request, publisher);
        Publisher saved = publisherRepository.save(publisher);
        return publisherMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void softDeletePublisher(UUID id) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher not found with ID: " + id));
        publisher.setDeletedAt(LocalDateTime.now());
        publisherRepository.save(publisher);
    }
}
