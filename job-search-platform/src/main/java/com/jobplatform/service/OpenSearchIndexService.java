package com.jobplatform.service;

import jakarta.annotation.PostConstruct;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.opensearch.client.Request;
import org.opensearch.client.Response;
import org.opensearch.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OpenSearchIndexService {

    private static final Logger log = LoggerFactory.getLogger(OpenSearchIndexService.class);
    private static final String INDEX_NAME = "jobs";

    private final RestClient restClient;

    public OpenSearchIndexService(RestClient restClient) {
        this.restClient = restClient;
    }

    @PostConstruct
    public void initIndex() {
        try {
            Response existsResponse = restClient.performRequest(new Request("HEAD", "/" + INDEX_NAME));
            if (existsResponse.getStatusLine().getStatusCode() == 200) {
                log.info("OpenSearch index '{}' already exists", INDEX_NAME);
                return;
            }
        } catch (org.opensearch.client.ResponseException e) {
            if (e.getResponse().getStatusLine().getStatusCode() != 404) {
                log.error("Error checking index existence: {}", e.getMessage());
                return;
            }
        } catch (Exception e) {
            log.error("Failed to check OpenSearch index: {}", e.getMessage());
            return;
        }

        try {
            String mapping = """
                {
                  "settings": {
                    "number_of_shards": 1,
                    "number_of_replicas": 0
                  },
                  "mappings": {
                    "properties": {
                      "title": {
                        "type": "text",
                        "fields": { "keyword": { "type": "keyword" } }
                      },
                      "company": {
                        "type": "text",
                        "fields": { "keyword": { "type": "keyword" } }
                      },
                      "location": {
                        "type": "text",
                        "fields": { "keyword": { "type": "keyword" } }
                      },
                      "description": {
                        "type": "text"
                      },
                      "skills": {
                        "type": "text",
                        "fields": { "keyword": { "type": "keyword" } }
                      },
                      "employmentType": {
                        "type": "keyword"
                      },
                      "salaryMin": {
                        "type": "double"
                      },
                      "salaryMax": {
                        "type": "double"
                      },
                      "createdAt": {
                        "type": "date"
                      }
                    }
                  }
                }
                """;

            Request request = new Request("PUT", "/" + INDEX_NAME);
            request.setEntity(new StringEntity(mapping, ContentType.APPLICATION_JSON));
            restClient.performRequest(request);

            log.info("Created OpenSearch index '{}' with mapping", INDEX_NAME);
        } catch (Exception e) {
            log.error("Failed to create OpenSearch index: {}", e.getMessage());
        }
    }
}
