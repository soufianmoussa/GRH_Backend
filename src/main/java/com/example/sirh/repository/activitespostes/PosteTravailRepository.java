package com.example.sirh.repository.activitespostes;

import com.example.sirh.entity.activitespostes.PosteTravail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PosteTravailRepository extends JpaRepository<PosteTravail, Long>, JpaSpecificationExecutor<PosteTravail> {
}
