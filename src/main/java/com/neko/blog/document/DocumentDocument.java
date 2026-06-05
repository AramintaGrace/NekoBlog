package com.neko.blog.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "blog_document")
@Setting(settingPath = "elasticsearch/article-settings.json")
public class DocumentDocument {

    @Id
    @Field(type = FieldType.Long)
    private Long id;

    @MultiField(
        mainField = @Field(type = FieldType.Text, analyzer = "standard"),
        otherFields = {
            @InnerField(suffix = "keyword", type = FieldType.Keyword)
        }
    )
    private String title;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String summary;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String content;

    @Field(type = FieldType.Long)
    private Long categoryId;

    @Field(type = FieldType.Long)
    private Long authorId;

    @Field(type = FieldType.Integer)
    private Integer status;

    @Field(type = FieldType.Integer)
    private Integer viewCount;

    @Field(type = FieldType.Integer)
    private Integer sortOrder;

    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd'T'HH:mm:ss||yyyy-MM-dd")
    private LocalDateTime publishedAt;

    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd'T'HH:mm:ss||yyyy-MM-dd")
    private LocalDateTime createdAt;

    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd'T'HH:mm:ss||yyyy-MM-dd")
    private LocalDateTime updatedAt;

    public static DocumentDocument fromDocument(com.neko.blog.entity.Document doc) {
        return DocumentDocument.builder()
                .id(doc.getId())
                .title(doc.getTitle())
                .summary(doc.getSummary() != null && !doc.getSummary().isBlank()
                    ? doc.getSummary() : generateSummary(doc.getContent()))
                .content(doc.getContent())
                .categoryId(doc.getCategoryId())
                .authorId(doc.getAuthorId())
                .status(doc.getStatus())
                .viewCount(doc.getViewCount())
                .sortOrder(doc.getSortOrder())
                .publishedAt(doc.getPublishedAt())
                .createdAt(doc.getCreatedAt())
                .updatedAt(doc.getUpdatedAt())
                .build();
    }

    /**
     * Generate a plain-text summary from Markdown content.
     * Strips common markdown syntax and truncates to ~200 characters.
     */
    private static String generateSummary(String markdown) {
        if (markdown == null || markdown.isBlank()) return "";
        String text = markdown
            .replaceAll("(?m)^#{1,6}\\s+", "")
            .replaceAll("\\*{1,3}([^*]+)\\*{1,3}", "$1")
            .replaceAll("~~([^~]+)~~", "$1")
            .replaceAll("!\\[[^]]*]\\([^)]*\\)", "")
            .replaceAll("\\[([^]]*)]\\([^)]*\\)", "$1")
            .replaceAll("`([^`]+)`", "$1")
            .replaceAll("(?s)```[^`]*```", " ")
            .replaceAll("(?m)^[-*_]{3,}\\s*$", "")
            .replaceAll("(?m)^>\\s+", "")
            .replaceAll("(?m)^[\\s]*[-*+]\\s+", "")
            .replaceAll("(?m)^[\\s]*\\d+\\.\\s+", "")
            .replaceAll("\\s+", " ")
            .trim();
        return text.length() > 200 ? text.substring(0, 200) + "..." : text;
    }
}
