package com.example.jobtracker.repository;

import com.example.jobtracker.model.ApplicationStatus;
import com.example.jobtracker.model.JobApplication;
import com.example.jobtracker.model.dto.ApplicationStatusCount;
import com.example.jobtracker.model.dto.CompanyApplicationStatistic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long>,
        JpaSpecificationExecutor<JobApplication> {
    List<JobApplication> findByCompany(String company);
    List<JobApplication> findByStatus(ApplicationStatus status);
    Page<JobApplication> findByStatus(ApplicationStatus status, Pageable pageable);
    List<JobApplication> findByCompanyAndStatus(String company, ApplicationStatus status);
    List<JobApplication> findByStatusOrderByCompanyAsc(ApplicationStatus status);
    List<JobApplication> findByApplicationDate(LocalDate date);

    @Query("""
        SELECT j FROM JobApplication j
        WHERE LOWER(j.company) LIKE LOWER(CONCAT('%', :company, '%'))
        """)
    List<JobApplication> searchCompanyContaining(@Param("company") String company);

    @Query("""
        SELECT j FROM JobApplication j
        WHERE LOWER(j.company) LIKE LOWER(CONCAT('%', :company, '%'))
            AND j.status = :status
    """)
    List<JobApplication> searchCompanyContainingAndByStatus(@Param("company") String company,
                                                            @Param("status") ApplicationStatus status);

    @Query("""
        SELECT j FROM JobApplication j
            WHERE LOWER(j.company) LIKE LOWER(CONCAT('%', :company, '%'))
                AND j.status = :status
            ORDER BY j.company ASC
        """)
    List<JobApplication> searchCompanyContainingAndByStatusOrderByCompanyAsc(@Param("company") String company,
                                                       @Param("status") ApplicationStatus status);

    @Query("""
        SELECT NEW com.example.jobtracker.model.dto.ApplicationStatusCount(
            j.status, COUNT(j)
                )
        FROM JobApplication j
        GROUP BY j.status
       """)
    List<ApplicationStatusCount> getApplicationStatusCount();

    List<JobApplication> findByApplicationDateBetween (LocalDate from, LocalDate to);

    @Query("""
    SELECT NEW com.example.jobtracker.model.dto.CompanyApplicationStatistic(
        j.company, COUNT(j))
        FROM JobApplication j
        GROUP BY j.company
        ORDER BY COUNT(j) DESC
    """)
    List<CompanyApplicationStatistic> getCompanyApplicationStatistic();
}
