package com.shade.morgue.deceased;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.UUID;

public interface DeceasedRepository extends JpaRepository<Deceased, UUID>,
        PagingAndSortingRepository<Deceased, UUID> {
}
