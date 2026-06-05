package com.neko.blog.service.impl;

import com.neko.blog.entity.Tag;
import com.neko.blog.mapper.TagMapper;
import com.neko.blog.service.TagService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {
    
    @Override
    public List<Tag> getAllTags() {
        return list();
    }
    
    @Override
    public Tag createTag(Tag tag) {
        save(tag);
        return tag;
    }
    
    @Override
    public Tag updateTag(Long id, Tag tag) {
        tag.setId(id);
        updateById(tag);
        return tag;
    }
    
    @Override
    public void deleteTag(Long id) {
        removeById(id);
    }
}

