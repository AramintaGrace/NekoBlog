package com.neko.blog.service.impl;

import com.neko.blog.service.MarkdownService;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.gfm.tasklist.TaskListExtension;
import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.typographic.TypographicExtension;
import com.vladsch.flexmark.ext.emoji.EmojiExtension;
import com.vladsch.flexmark.ext.footnotes.FootnoteExtension;
import com.vladsch.flexmark.ext.definition.DefinitionExtension;
import com.vladsch.flexmark.ext.attributes.AttributesExtension;
import com.vladsch.flexmark.ext.abbreviation.AbbreviationExtension;
import com.vladsch.flexmark.ext.ins.InsExtension;
import com.vladsch.flexmark.ext.superscript.SuperscriptExtension;
import com.vladsch.flexmark.util.misc.Extension;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class MarkdownServiceImpl implements MarkdownService {
    
    private final Parser parser;
    private final HtmlRenderer renderer;
    
    public MarkdownServiceImpl() {
        MutableDataSet options = new MutableDataSet();
        
        // 显式启用必要的扩展
        List<Extension> extensions = Arrays.asList(
            TablesExtension.create(),           // 表格支持
            StrikethroughExtension.create(),     // 删除线
            TaskListExtension.create(),          // 任务列表
            AutolinkExtension.create(),          // 自动链接
            TypographicExtension.create(),       // 排版扩展
            EmojiExtension.create(),             // Emoji支持
            FootnoteExtension.create(),          // 脚注
            DefinitionExtension.create(),       // 定义列表
            AttributesExtension.create(),        // 属性扩展
            AbbreviationExtension.create(),      // 缩写
            InsExtension.create(),               // 插入文本
            SuperscriptExtension.create()        // 上标
        );
        options.set(Parser.EXTENSIONS, extensions);
        
        // 启用HTML渲染选项
        options.set(HtmlRenderer.SOFT_BREAK, "<br />\n");
        options.set(HtmlRenderer.HARD_BREAK, "<br />\n");
        
        // 表格渲染选项
        options.set(TablesExtension.CLASS_NAME, "table table-bordered");
        options.set(TablesExtension.WITH_CAPTION, false);
        options.set(TablesExtension.COLUMN_SPANS, true);
        options.set(TablesExtension.MIN_HEADER_ROWS, 1);
        options.set(TablesExtension.MAX_HEADER_ROWS, 1);
        options.set(TablesExtension.APPEND_MISSING_COLUMNS, true);
        options.set(TablesExtension.DISCARD_EXTRA_COLUMNS, true);
        
        this.parser = Parser.builder(options).build();
        this.renderer = HtmlRenderer.builder(options).build();
    }
    
    @Override
    public String markdownToHtml(String markdown) {
        if (markdown == null || markdown.trim().isEmpty()) {
            return "";
        }
        try {
            var document = parser.parse(markdown);
            String html = renderer.render(document);
            return html;
        } catch (Exception e) {
            e.printStackTrace();
            // 如果转换失败，返回原始内容（转义HTML）
            return "<pre>" + escapeHtml(markdown) + "</pre>";
        }
    }
    
    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
}

