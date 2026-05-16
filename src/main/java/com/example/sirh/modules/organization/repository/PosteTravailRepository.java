package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.organization.entity.PosteTravail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PosteTravailRepository extends JpaRepository<PosteTravail, Long>, JpaSpecificationExecutor<PosteTravail> {
}
