package com.cxx.service;

import com.cxx.entity.Comments;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.R;

import java.io.IOException;

/**
 * <p>
 * 用户评论表 服务类
 * </p>
 *
 * @author cxx
 * @since 2023-07-28
 */
public interface CommentsService extends IService<Comments> {

    R saveComments(Comments comments) throws IOException;

    R getComments(Long foreignId);

    R getCommentByUserId();

    R likeComment(Long commentId);
}
