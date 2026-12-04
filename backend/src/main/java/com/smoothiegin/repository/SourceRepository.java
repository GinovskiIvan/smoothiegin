package com.smoothiegin.repository;

import com.smoothiegin.model.Source;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SourceRepository extends JpaRepository<Source, Long> {

    Optional<Source> findByUrl(String url);

    Optional<Source> findFirstByTitleAndUrlIsNull(String title);
}
