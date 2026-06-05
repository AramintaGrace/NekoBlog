package com.neko.blog.service.impl;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import com.neko.blog.document.ProjectDocument;
import com.neko.blog.dto.SearchResult;
import com.neko.blog.entity.Project;
import com.neko.blog.mapper.ProjectMapper;
import com.neko.blog.repository.ProjectSearchRepository;
import com.neko.blog.service.ArticleSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@ConditionalOnProperty(name = "blog.elasticsearch.enabled", havingValue = "true", matchIfMissing = false)
public class ProjectSearchServiceImpl {

    @Autowired private ProjectSearchRepository repo;
    @Autowired private ProjectMapper projectMapper;
    @Autowired private ElasticsearchTemplate elasticsearchTemplate;
    private static final String INDEX_NAME = "blog_project";

    public Page<SearchResult> search(String keyword, int page, int size) {
        MultiMatchQuery mm = MultiMatchQuery.of(m -> m.query(keyword).fields(Arrays.asList("title^3","summary^2","content^1")).type(TextQueryType.BestFields).operator(Operator.And));
        Query fq = Query.of(q -> q.term(t -> t.field("status").value(FieldValue.of(1))));
        Query bq = Query.of(q -> q.bool(b -> b.must(Query.of(qm -> qm.multiMatch(mm))).filter(fq)));
        HighlightQuery hq = new HighlightQuery(new Highlight(HighlightParameters.builder().withPreTags("<em>").withPostTags("</em>").withNumberOfFragments(3).withFragmentSize(150).build(),
            Arrays.asList(new HighlightField("title"), new HighlightField("summary"), new HighlightField("content"))), ProjectDocument.class);
        NativeQuery nq = new NativeQueryBuilder().withQuery(bq).withHighlightQuery(hq).withPageable(PageRequest.of(page, size)).build();
        SearchHits<ProjectDocument> hits = elasticsearchTemplate.search(nq, ProjectDocument.class, IndexCoordinates.of(INDEX_NAME));
        List<SearchResult> results = hits.getSearchHits().stream().map(hit -> {
            ProjectDocument doc = hit.getContent();
            Map<String, List<String>> hl = hit.getHighlightFields().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue()));
            return SearchResult.builder().id(doc.getId()).title(doc.getTitle()).summary(doc.getSummary()).content(doc.getContent())
                .category(doc.getCategory()).authorId(doc.getAuthorId()).viewCount(doc.getViewCount()).likeCount(doc.getLikeCount())
                .isTop(doc.getIsTop()).publishedAt(doc.getPublishedAt()!=null?doc.getPublishedAt().toString():null)
                .createdAt(doc.getCreatedAt()!=null?doc.getCreatedAt().toString():null).highlights(hl).score(hit.getScore()).build();
        }).collect(Collectors.toList());
        return new PageImpl<>(results, PageRequest.of(page, size), hits.getTotalHits());
    }

    public void indexProject(Project p) { if (p != null) repo.save(ProjectDocument.fromProject(p)); }
    public void deleteProject(Long id) { repo.deleteById(id); }
    public long reindexAll() {
        List<Project> all = projectMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Project>().eq(Project::getStatus, 1));
        repo.saveAll(all.stream().map(ProjectDocument::fromProject).collect(Collectors.toList()));
        return all.size();
    }
}
