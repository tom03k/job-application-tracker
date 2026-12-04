package com.example.jobtracker.service;

import com.example.jobtracker.exception.ApplicationNotFoundException;
import com.example.jobtracker.model.dto.ApplicationStatusCount;
import com.example.jobtracker.model.dto.ApplicationStatusStatistic;
import com.example.jobtracker.model.dto.CompanyApplicationStatistic;
import com.example.jobtracker.model.dto.JobApplicationPatchRequest;
import com.example.jobtracker.model.ApplicationStatus;
import com.example.jobtracker.model.JobApplication;
import com.example.jobtracker.repository.JobApplicationRepository;
import com.example.jobtracker.specification.JobApplicationSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;

    public JobApplicationService(JobApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public List<JobApplication> getApplicationList() {
        return applicationRepository.findAll();
    }

    public JobApplication addApplication(JobApplication application) {
        return applicationRepository.save(application);
    }

    public Optional<JobApplication> getApplicationById(Long id) {
        return applicationRepository.findById(id);
    }

    public JobApplication fullUpdateApplication(Long id, JobApplication updatedApplication) {
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found"));
        application.setCompany(updatedApplication.getCompany());
        application.setPosition(updatedApplication.getPosition());
        application.setStatus(updatedApplication.getStatus());
        application.setApplicationDate(updatedApplication.getApplicationDate());
        return applicationRepository.save(application);
    }

    public JobApplication partialUpdate(Long id, JobApplicationPatchRequest updatedApplication) {
        Optional<JobApplication> application = applicationRepository.findById(id);
        if (application.isEmpty()) {
            throw new ApplicationNotFoundException("Application not found");
        }
        if(updatedApplication.getPosition() != null) {
            application.get().setPosition(updatedApplication.getPosition());
        }
        if (updatedApplication.getStatus() != null) {
            application.get().setStatus(updatedApplication.getStatus());
        }
        if(updatedApplication.getCompany() != null) {
            application.get().setCompany(updatedApplication.getCompany());
        }
        if(updatedApplication.getApplicationDate() != null) {
            application.get().setApplicationDate(updatedApplication.getApplicationDate());
        }
        return applicationRepository.save(application.get());
    }

    public void deleteApplication(Long id) {
        if(!applicationRepository.existsById(id)) {
            throw new ApplicationNotFoundException("Application not found");
        }
        applicationRepository.deleteById(id);
    }

    public List<JobApplication> getApplicationByStatus(ApplicationStatus status) {
        return applicationRepository.findByStatus(status);
    }

    public List<JobApplication> getByCompany(String company) {
        return applicationRepository.findByCompany(company);
    }

    public List<JobApplication> getByCompanyAndStatus(String company, ApplicationStatus status) {
        return applicationRepository.findByCompanyAndStatus(company, status);
    }

    public Page<JobApplication> getApplicationByStatus(ApplicationStatus status, Pageable pageable) {
        return applicationRepository.findByStatus(status, pageable);
    }

    public List<JobApplication> getByCompanyContaining(String company) {
        return applicationRepository.searchCompanyContaining(company);
    }

    public List<JobApplication> getByCompanyContainingAndByStatus(String company, ApplicationStatus status) {
        return applicationRepository.searchCompanyContainingAndByStatus(company, status);
    }

    public List<JobApplication> getByCompanyContainingAndByStatusOrderByCompanyAsc(String company,
                                                                                   ApplicationStatus status) {
        return applicationRepository.searchCompanyContainingAndByStatusOrderByCompanyAsc(company, status);
    }

    public List<ApplicationStatusStatistic> getApplicationStatusStatistics() {
        List<ApplicationStatusCount> lst = applicationRepository.getApplicationStatusCount();
        long totalCount = applicationRepository.count();
        if (totalCount == 0) {
            return List.of();
        }
        List<ApplicationStatusStatistic> result = new ArrayList<>();
        for (ApplicationStatusCount applicationStatusCount : lst) {
            ApplicationStatusStatistic applicationStatusStatistic =
                    new ApplicationStatusStatistic(
                            applicationStatusCount.status(), applicationStatusCount.count(),
                            (double) applicationStatusCount.count() / totalCount * 100
                    );
            result.add(applicationStatusStatistic);
        }
        return result;
    }

    public List<JobApplication> searchApplications(String company, ApplicationStatus status) {
        Specification<JobApplication> spec = JobApplicationSpecification.hasStatus(status)
                                                .and(JobApplicationSpecification.companyContains(company));
        return applicationRepository.findAll(spec);
    }

    public Page<JobApplication> searchApplicationsPaged(String company, ApplicationStatus status, Pageable pageable) {
        Specification<JobApplication> spec = JobApplicationSpecification.hasStatus(status)
                                                .and(JobApplicationSpecification.companyContains(company));
        return applicationRepository.findAll(spec, pageable);
    }

    public List<JobApplication> getByDateRange(LocalDate from, LocalDate to) {
        return applicationRepository.findByApplicationDateBetween(from, to);
    }

    public List<JobApplication> getByApplicationDate(LocalDate date) {
        return applicationRepository.findByApplicationDate(date);
    }

    public List<CompanyApplicationStatistic> getCompanyApplicationStatistic() {
        return applicationRepository.getCompanyApplicationStatistic();
    }

    public String getCsvExport() {
        List<JobApplication> applications = applicationRepository.findAll();
        CsvExporter csvExporter = new CsvExporter();
        return csvExporter.export(applications);
    }
}
