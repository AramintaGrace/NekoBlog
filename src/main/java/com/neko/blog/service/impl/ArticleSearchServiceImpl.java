package com.neko.blog.service.impl;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import com.neko.blog.document.ArticleDocument;
import com.neko.blog.dto.SearchResult;
import com.neko.blog.entity.Article;
import com.neko.blog.mapper.ArticleMapper;
import com.neko.blog.repository.ArticleSearchRepository;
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
public class ArticleSearchServiceImpl implements ArticleSearchService {

    @Autowired
    private ArticleSearchRepository articleSearchRepository;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ElasticsearchTemplate elasticsearchTemplate;

    private static final String INDEX_NAME = "blog_article";

    @Override
    public Page<SearchResult> search(String keyword, int page, int size) {
        // Build the multi-match query with field boosting
        // title^3, summary^2, content^1
        // NOTE: After installing IK+pinyin plugins, add .pinyin sub-fields for fuzzy pinyin search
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

        // Filter: only published articles (status=1)
        Query filterQuery = Query.of(q -> q
            .term(t -> t.field("status").value(FieldValue.of(1)))
        );

        // Combine into bool query
        Query boolQuery = Query.of(q -> q
            .bool(b -> b
                .must(Query.of(qm -> qm.multiMatch(multiMatch)))
                .filter(filterQuery)
            )
        );

        // Highlight configuration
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
            ArticleDocument.class
        );

        // Build native query
        NativeQuery nativeQuery = new NativeQueryBuilder()
                .withQuery(boolQuery)
                .withHighlightQuery(highlightQuery)
                .withPageable(PageRequest.of(page, size))
                .build();

        SearchHits<ArticleDocument> searchHits = elasticsearchTemplate.search(
                nativeQuery, ArticleDocument.class, IndexCoordinates.of(INDEX_NAME));

        List<SearchResult> results = searchHits.getSearchHits().stream()
                .map(hit -> {
                    ArticleDocument doc = hit.getContent();
                    Map<String, List<String>> highlights = hit.getHighlightFields().entrySet().stream()
                            .collect(Collectors.toMap(
                                    Map.Entry::getKey,
                                    e -> e.getValue()
                            ));
                    return SearchResult.from(doc, highlights, hit.getScore());
                })
                .collect(Collectors.toList());

        return new PageImpl<>(results, PageRequest.of(page, size), searchHits.getTotalHits());
    }

    @Override
    public void indexArticle(Article article) {
        if (article == null) return;
        ArticleDocument doc = ArticleDocument.fromArticle(article);
        articleSearchRepository.save(doc);
        log.debug("Indexed article: id={}, status={}", article.getId(), article.getStatus());
    }

    @Override
    public void deleteArticle(Long articleId) {
        articleSearchRepository.deleteById(articleId);
        log.debug("Deleted article from index: id={}", articleId);
    }

    @Override
    public long reindexAll() {
        List<Article> articles = articleMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Article>()
                        .eq(Article::getStatus, 1)); // only published
        List<ArticleDocument> docs = articles.stream()
                .map(ArticleDocument::fromArticle)
                .collect(Collectors.toList());
        articleSearchRepository.saveAll(docs);
        log.info("Reindexed {} articles", docs.size());
        return docs.size();
    }
}
