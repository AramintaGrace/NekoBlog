package com.neko.blog.repository;

import com.neko.blog.document.ProjectDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectSearchRepository extends ElasticsearchRepository<ProjectDocument, Long> {}
