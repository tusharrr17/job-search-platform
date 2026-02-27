package com.jobplatform.service;

import com.jobplatform.entity.Job;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch.core.BulkRequest;
import org.opensearch.client.opensearch.core.BulkResponse;
import org.opensearch.client.opensearch.core.bulk.BulkResponseItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JobIndexService {

    private static final Logger log = LoggerFactory.getLogger(JobIndexService.class);
    private static final String INDEX_NAME = "jobs";

    private final OpenSearchClient client;

    public JobIndexService(OpenSearchClient client) {
        this.client = client;
    }

    public void indexJob(Job job) {
        try {
            Map<String, Object> document = jobToDocument(job);

            client.index(i -> i
                    .index(INDEX_NAME)
                    .id(job.getId().toString())
                    .document(document)
            );

            log.info("Indexed job id={} title='{}'", job.getId(), job.getTitle());
        } catch (IOException e) {
            log.error("Failed to index job id={}: {}", job.getId(), e.getMessage());
        }
    }

    public void deleteJob(Long jobId) {
        try {
            client.delete(d -> d
                    .index(INDEX_NAME)
                    .id(jobId.toString())
            );

            log.info("Deleted job id={} from OpenSearch", jobId);
        } catch (IOException e) {
            log.error("Failed to delete job id={} from OpenSearch: {}", jobId, e.getMessage());
        }
    }

    public void bulkIndexJobs(List<Job> jobs) {
        if (jobs.isEmpty()) return;

        try {
            BulkRequest.Builder bulkBuilder = new BulkRequest.Builder();

            for (Job job : jobs) {
                Map<String, Object> document = jobToDocument(job);
                bulkBuilder.operations(op -> op
                        .index(idx -> idx
                                .index(INDEX_NAME)
                                .id(job.getId().toString())
                                .document(document)
                        )
                );
            }

            BulkResponse response = client.bulk(bulkBuilder.build());

            if (response.errors()) {
                for (BulkResponseItem item : response.items()) {
                    if (item.error() != null) {
                        log.error("Bulk index error for id={}: {}",
                                item.id(), item.error().reason());
                    }
                }
            }

            log.info("Bulk indexed {} jobs into OpenSearch", jobs.size());
        } catch (IOException e) {
            log.error("Bulk indexing failed: {}", e.getMessage());
        }
    }

    private Map<String, Object> jobToDocument(Job job) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("title", job.getTitle());
        doc.put("company", job.getCompany());
        doc.put("location", job.getLocation());
        doc.put("description", job.getDescription());
        doc.put("employmentType", job.getEmploymentType());
        doc.put("salaryMin", job.getSalaryMin());
        doc.put("salaryMax", job.getSalaryMax());
        doc.put("skills", job.getSkills());
        doc.put("createdAt", job.getCreatedAt() != null ? job.getCreatedAt().toString() : null);
        return doc;
    }
}
