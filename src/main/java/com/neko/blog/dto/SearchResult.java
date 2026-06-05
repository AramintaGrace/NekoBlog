package com.neko.blog.dto;

import com.neko.blog.document.ArticleDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResult {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String category;
    private Long authorId;
    private Integer viewCount;
    private Integer likeCount;
    private Integer isTop;
    private String publishedAt;
    private String createdAt;

    /** Highlighted fragments: field name -> list of highlighted text */
    private Map<String, List<String>> highlights;

    /** BM25 relevance score */
    private Float score;

    /**
     * Get the highlighted title, falling back to plain title
     */
    public String getHighlightedTitle() {
        if (highlights != null && highlights.containsKey("title") && !highlights.get("title").isEmpty()) {
            return highlights.get("title").get(0);
        }
        return title;
    }

    /**
     * Get the highlighted summary, falling back to plain summary
     */
    public String getHighlightedSummary() {
        if (highlights != null && highlights.containsKey("summary") && !highlights.get("summary").isEmpty()) {
            return highlights.get("summary").get(0);
        }
        return summary;
    }

    /**
     * Get highlighted content fragments. If no highlights, return full content.
     */
    public String getHighlightedContent() {
        if (highlights != null && highlights.containsKey("content") && !highlights.get("content").isEmpty()) {
            return String.join("...", highlights.get("content"));
        }
        return content;
    }

    public static SearchResult from(ArticleDocument doc, Map<String, List<String>> highlights, Float score) {
        return SearchResult.builder()
                .id(doc.getId())
                .title(doc.getTitle())
                .summary(doc.getSummary())
                .content(doc.getContent())
                .category(doc.getCategory())
                .authorId(doc.getAuthorId())
                .viewCount(doc.getViewCount())
                .likeCount(doc.getLikeCount())
                .isTop(doc.getIsTop())
                .publishedAt(doc.getPublishedAt() != null ? doc.getPublishedAt().toString() : null)
                .createdAt(doc.getCreatedAt() != null ? doc.getCreatedAt().toString() : null)
                .highlights(highlights)
                .score(score)
                .build();
    }
}
