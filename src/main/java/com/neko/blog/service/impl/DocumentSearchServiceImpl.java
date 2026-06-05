package com.neko.blog.service.impl;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import com.neko.blog.document.DocumentDocument;
import com.neko.blog.dto.SearchResult;
import com.neko.blog.entity.Document;
import com.neko.blog.mapper.DocumentMapper;
import com.neko.blog.repository.DocumentSearchRepository;
import com.neko.blog.service.DocumentSearchService;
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
public class DocumentSearchServiceImpl implements DocumentSearchService {

    @Autowired
    private DocumentSearchRepository documentSearchRepository;

    @Autowired
    private DocumentMapper documentMapper;

    @Autowired
    private ElasticsearchTemplate elasticsearchTemplate;

    private static final String INDEX_NAME = "blog_document";

    @Override
    public Page<SearchResult> search(String keyword, int page, int size) {
        MultiMatchQuery multiMatch = MultiMatchQuery.of(m -> m
            .query(keyword)
            .fields(Arrays.asList(
                "title^3",
                "summary^2",
                "content^1"
            ))
            .type(TextQueryType.BestFields)
            .operator(Operator.And)
        );

        Query filterQuery = Query.of(q -> q
            .term(t -> t.field("status").value(FieldValue.of(1)))
        );

        Query boolQuery = Query.of(q -> q
            .bool(b -> b
                .must(Query.of(qm -> qm.multiMatch(multiMatch)))
                .filter(filterQuery)
            )
        );

        HighlightQuery highlightQuery = new HighlightQuery(
            new Highlight(
                HighlightParameters.builder()
                    .withPreTags("<em>")
                    .withPostTags("</em>")
                    .withNumberOfFragments(3)
                    .withFragmentSize(150)
                    .build(),
                Arrays.asList(
                    new HighlightField("title"),
                    new HighlightField("summary"),
                    new HighlightField("content")
                )
            ),
            DocumentDocument.class
        );

        NativeQuery nativeQuery = new NativeQueryBuilder()
                .withQuery(boolQuery)
                .withHighlightQuery(highlightQuery)
                .withPageable(PageRequest.of(page, size))
                .build();

        SearchHits<DocumentDocument> searchHits = elasticsearchTemplate.search(
                nativeQuery, DocumentDocument.class, IndexCoordinates.of(INDEX_NAME));

        List<SearchResult> results = searchHits.getSearchHits().stream()
                .map(hit -> {
                    DocumentDocument doc = hit.getContent();
                    Map<String, List<String>> highlights = hit.getHighlightFields().entrySet().stream()
                            .collect(Collectors.toMap(
                                    Map.Entry::getKey,
                                    e -> e.getValue()
                            ));
                    // Adapt DocumentDocument to SearchResult
                    SearchResult sr = SearchResult.builder()
                            .id(doc.getId())
                            .title(doc.getTitle())
                            .summary(doc.getSummary())
                            .content(doc.getContent())
                            .category(doc.getCategoryId() != null ? doc.getCategoryId().toString() : null)
                            .authorId(doc.getAuthorId())
                            .viewCount(doc.getViewCount())
                            .likeCount(null)
                            .isTop(doc.getSortOrder())
                            .publishedAt(doc.getPublishedAt() != null ? doc.getPublishedAt().toString() : null)
                            .createdAt(doc.getCreatedAt() != null ? doc.getCreatedAt().toString() : null)
                            .highlights(highlights)
                            .score(hit.getScore())
                            .build();
                    return sr;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(results, PageRequest.of(page, size), searchHits.getTotalHits());
    }

    @Override
    public void indexDocument(Document document) {
        if (document == null) return;
        DocumentDocument doc = DocumentDocument.fromDocument(document);
        documentSearchRepository.save(doc);
        log.debug("Indexed document: id={}, status={}", document.getId(), document.getStatus());
    }

    @Override
    public void deleteDocument(Long documentId) {
        documentSearchRepository.deleteById(documentId);
        log.debug("Deleted document from index: id={}", documentId);
    }

    @Override
    public long reindexAll() {
        List<Document> docs = documentMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Document>()
                        .eq(Document::getStatus, 1));
        List<DocumentDocument> esDocs = docs.stream()
                .map(DocumentDocument::fromDocument)
                .collect(Collectors.toList());
        documentSearchRepository.saveAll(esDocs);
        log.info("Reindexed {} documents", esDocs.size());
        return esDocs.size();
    }
}
