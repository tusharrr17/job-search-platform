package com.jobplatform.service;

import com.jobplatform.dto.CreateJobRequest;
import com.jobplatform.dto.JobResponse;
import com.jobplatform.entity.AuditLog;
import com.jobplatform.entity.Job;
import com.jobplatform.repository.AuditLogRepository;
import com.jobplatform.repository.JobRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final AuditLogRepository auditLogRepository;
    private final JobIndexService jobIndexService;

    public JobService(JobRepository jobRepository,
                      AuditLogRepository auditLogRepository,
                      JobIndexService jobIndexService) {
        this.jobRepository = jobRepository;
        this.auditLogRepository = auditLogRepository;
        this.jobIndexService = jobIndexService;
    }

    @Transactional
    public JobResponse createJob(CreateJobRequest request) {
        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setCompany(request.getCompany());
        job.setLocation(request.getLocation());
        job.setDescription(request.getDescription());
        job.setEmploymentType(request.getEmploymentType());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setSkills(request.getSkills());

        Job savedJob = jobRepository.save(job);

        AuditLog audit = new AuditLog(
                "CREATED",
                "JOB",
                savedJob.getId(),
                "Job created: " + savedJob.getTitle()
        );
        auditLogRepository.save(audit);

        jobIndexService.indexJob(savedJob);

        return JobResponse.fromEntity(savedJob);
    }

    @Transactional
    public JobResponse updateJob(Long id, CreateJobRequest request) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));

        job.setTitle(request.getTitle());
        job.setCompany(request.getCompany());
        job.setLocation(request.getLocation());
        job.setDescription(request.getDescription());
        job.setEmploymentType(request.getEmploymentType());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setSkills(request.getSkills());

        Job updatedJob = jobRepository.save(job);

        auditLogRepository.save(new AuditLog(
                "UPDATED", "JOB", id, "Job updated: " + updatedJob.getTitle()
        ));

        jobIndexService.indexJob(updatedJob);

        return JobResponse.fromEntity(updatedJob);
    }

    @Transactional
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new RuntimeException("Job not found with id: " + id);
        }

        auditLogRepository.save(new AuditLog(
                "DELETED", "JOB", id, "Job deleted with id: " + id
        ));

        jobRepository.deleteById(id);

        jobIndexService.deleteJob(id);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getAllJobs(Pageable pageable) {
        return jobRepository.findAll(pageable)
                .map(JobResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
        return JobResponse.fromEntity(job);
    }
}
