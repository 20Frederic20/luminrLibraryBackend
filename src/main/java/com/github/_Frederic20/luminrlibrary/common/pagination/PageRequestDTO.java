package com.github._Frederic20.luminrlibrary.common.pagination;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageRequestDTO {
    private Integer page = 0;
    private Integer size = 10;
    private String sortBy = "createdAt";
    private String direction = "DESC";

    public Pageable toPageable() {
        int actualPage = (page != null && page >= 0) ? page : 0;
        int actualSize = (size != null && size > 0) ? size : 10;
        if (actualSize > 100) {
            actualSize = 100;
        }

        String actualSortBy = (sortBy != null && !sortBy.trim().isEmpty()) ? sortBy : "createdAt";
        Sort.Direction sortDirection = Sort.Direction.DESC;
        if (direction != null && direction.equalsIgnoreCase("ASC")) {
            sortDirection = Sort.Direction.ASC;
        }

        return PageRequest.of(actualPage, actualSize, Sort.by(sortDirection, actualSortBy));
    }
}
