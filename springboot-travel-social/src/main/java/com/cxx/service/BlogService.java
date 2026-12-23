package com.cxx.service;

import com.cxx.entity.Blog;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.R;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 游记表 服务类
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
public interface BlogService extends IService<Blog> {

    R queryBlogById(Long id);

    R likeBlog(Long id);

    R queryBrowse(Long blogId, Long id);

    R saveBlog(Blog blog);

    R getUserLikeBlog();

    /**
     * RAG 检索：根据关键词列表匹配游记，返回包含摘要信息的 Map 列表
     * @param keywords  关键词列表（多个词分别检索，取 union）
     * @param minLiked  最低点赞数阈值
     * @param limit     最多返回条数
     * @return [{blogId, title, authorName, location, liked, excerpt}]
     */
    List<Map<String, Object>> searchForRag(List<String> keywords, int minLiked, int limit);
}
