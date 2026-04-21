package com.gymconnect.repository;

import com.gymconnect.model.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Long> {

    List<Program> findByCoachId(Long coachId);

    @Query("SELECT p FROM Program p JOIN p.exercises pe WHERE pe.program.id = :programId")
    List<Program> findWithExercisesById(@Param("programId") Long programId);
}