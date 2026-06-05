package com.neko.blog.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "blog_project")
@Setting(settingPath = "elasticsearch/article-settings.json")
public class ProjectDocument {
    @Id @Field(type = FieldType.Long) private Long id;
    @MultiField(mainField = @Field(type = FieldType.Text, analyzer = "standard"),
                otherFields = {@InnerField(suffix = "keyword", type = FieldType.Keyword)}) private String title;
    @Field(type = FieldType.Text, analyzer = "standard") private String summary;
    @Field(type = FieldType.Text, analyzer = "standard") private String content;
    @Field(type = FieldType.Keyword) private String category;
    @Field(type = FieldType.Long) private Long authorId;
    @Field(type = FieldType.Integer) private Integer status;
    @Field(type = FieldType.Integer) private Integer viewCount;
    @Field(type = FieldType.Integer) private Integer likeCount;
    @Field(type = FieldType.Integer) private Integer isTop;
    @Field(type = FieldType.Date, pattern = "yyyy-MM-dd'T'HH:mm:ss||yyyy-MM-dd") private String publishedAt;
    @Field(type = FieldType.Date, pattern = "yyyy-MM-dd'T'HH:mm:ss||yyyy-MM-dd") private String createdAt;
    @Field(type = FieldType.Date, pattern = "yyyy-MM-dd'T'HH:mm:ss||yyyy-MM-dd") private String updatedAt;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public static ProjectDocument fromProject(com.neko.blog.entity.Project p) {
        return ProjectDocument.builder().id(p.getId()).title(p.getTitle()).summary(p.getSummary())
            .content(p.getContent()).category(p.getCategory()).authorId(p.getAuthorId()).status(p.getStatus())
            .viewCount(p.getViewCount()).likeCount(p.getLikeCount()).isTop(p.getIsTop())
            .publishedAt(p.getPublishedAt() != null ? p.getPublishedAt().format(DTF) : null)
            .createdAt(p.getCreatedAt() != null ? p.getCreatedAt().format(DTF) : null)
            .updatedAt(p.getUpdatedAt() != null ? p.getUpdatedAt().format(DTF) : null).build();
    }
}
