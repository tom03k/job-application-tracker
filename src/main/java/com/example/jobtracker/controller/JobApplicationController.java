package com.example.jobtracker.controller;

import com.example.jobtracker.mapper.JobApplicationMapper;
import com.example.jobtracker.model.dto.*;
import com.example.jobtracker.model.ApplicationStatus;
import com.example.jobtracker.model.JobApplication;
import com.example.jobtracker.service.JobApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;
    private final JobApplicationMapper mapper;

    public JobApplicationController(JobApplicationService applicationService, JobApplicationMapper mapper) {
        this.applicationService = applicationService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<JobApplicationPageResponse> getAll(@RequestParam(required = false) ApplicationStatus status,
                                       @RequestParam(required = false) String company, Pageable pageable) {
        Page<JobApplication> applicationsPage = applicationService.searchApplicationsPaged(company, status, pageable);
        JobApplicationPageResponse response = mapper.toResponse_withPagination(applicationsPage);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> getOne(@PathVariable Long id) {
        Optional<JobApplication> application = applicationService.getApplicationById(id);
        if (application.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        JobApplicationResponse response = mapper.toResponse(application.get());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<JobApplicationResponse> create(@Valid @RequestBody JobApplicationRequest applicationRequest) {
        JobApplication application = applicationService.addApplication(mapper.toEntity(applicationRequest));
        JobApplicationResponse response = mapper.toResponse(application);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> fullUpdate(@PathVariable Long id,
                                                             @Valid @RequestBody JobApplicationRequest updatedApplicationRequest) {
        JobApplication application = applicationService.fullUpdateApplication(
                id,
                mapper.toEntity(updatedApplicationRequest));
        if (application == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        JobApplicationResponse response = mapper.toResponse(application);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.deleteApplication(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/status/{status}")
    public List<JobApplication> getByStatus(@PathVariable ApplicationStatus status) {
        return applicationService.getApplicationByStatus(status);
    }

    @GetMapping("/company/{company}")
    public List<JobApplication> getByCompany(@PathVariable String company) {
        return applicationService.getByCompany(company);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> partialUpdate(@PathVariable Long id,
                                                        @Valid @RequestBody JobApplicationPatchRequest
                                                                updatedApplication) {
        JobApplication application = applicationService.partialUpdate(id, updatedApplication);
        JobApplicationResponse response = mapper.toResponse(application);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/status/{status}/page")
    public ResponseEntity<JobApplicationPageResponse> getByStatusWithPagination(@PathVariable  ApplicationStatus status,
                                                                              Pageable pageable) {
        Page<JobApplication> page = applicationService.getApplicationByStatus(status, pageable);
        JobApplicationPageResponse response = mapper.toResponse_withPagination(page);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/company-search")
    public ResponseEntity<List<JobApplicationResponse>> getByCompanyContaining(
            @RequestParam String company,
            @RequestParam(required = false) ApplicationStatus status
    ) {
        List<JobApplication> applications;
        if (status == null) {
            applications = applicationService.getByCompanyContaining(company);
        }
        else {
            applications = applicationService.getByCompanyContainingAndByStatus(company, status);
        }
        List<JobApplicationResponse> responses = applications
                .stream()
                .map(mapper::toResponse)
                .toList();
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @GetMapping("/company-search/sorted")
    public ResponseEntity<List<JobApplicationResponse>> getByCompanyContainingSorted(
            @RequestParam String company,
            @RequestParam ApplicationStatus status
    ) {
        List<JobApplication> applications = applicationService
                .getByCompanyContainingAndByStatusOrderByCompanyAsc(company, status);
        List<JobApplicationResponse> responses = applications
                .stream()
                .map(mapper::toResponse)
                .toList();
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @GetMapping("/status-statistics")
    public ResponseEntity<List<ApplicationStatusStatistic>> getApplicationStatusStatistics() {
        List<ApplicationStatusStatistic> result = applicationService.getApplicationStatusStatistics();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<JobApplicationResponse>> getByDateRange(@RequestParam LocalDate from,
                                                               @RequestParam LocalDate to) {
        List<JobApplication> applications = applicationService.getByDateRange(from, to);
        List<JobApplicationResponse> responses = applications.stream().map(mapper::toResponse).toList();
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<List<JobApplicationResponse>> getByApplicationDate(@PathVariable LocalDate date) {
        List<JobApplication> applications = applicationService.getByApplicationDate(date);
        List<JobApplicationResponse> responses = applications.stream().map(mapper::toResponse).toList();
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @GetMapping("/company-statistics")
    public ResponseEntity<List<CompanyApplicationStatistic>> getCompanyApplicationStatistics() {
        List<CompanyApplicationStatistic> result = applicationService.getCompanyApplicationStatistic();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/csv-export")
    public ResponseEntity<String> getCsvExport() {
        String result = applicationService.getCsvExport();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDisposition(ContentDisposition.attachment().filename("applications.csv").build());
        return ResponseEntity.ok()
                .headers(headers)
                .body(result);
    }
}
