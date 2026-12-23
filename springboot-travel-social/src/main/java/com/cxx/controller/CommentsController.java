package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Comments;
import com.cxx.entity.R;
import com.cxx.service.CommentsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.io.IOException;

/**
 * <p>
 * 用户评论表 前端控制器
 * </p>
 *
 * @author cxx
 * @since 2024-07-28
 */
@RestController
@RequestMapping("/comments")
@Api("游记评论模块")
public class CommentsController {
    @Resource
    private CommentsService commentsService;

    @PostMapping("/save")
    @ApiOperation(value = "保存游记评论", response = Comments.class)
    public R save(@RequestBody Comments comments) throws IOException {
        return commentsService.saveComments(comments);
    }

    @GetMapping("/getComments")
    @ApiOperation(value = "获取游记评论", response = Comments.class)
    public R getCommentsCount(@RequestParam Long foreignId) {
        return commentsService.getComments(foreignId);
    }

    @DeleteMapping("/delComment")
    @ApiOperation(value = "删除游记评论")
    public R delComment(@RequestParam Long commentId) {
        Comments comments = commentsService.getById(commentId);
        if (comments.getParentId() != null) {
            //不是根评论，直接删除即可
            return R.success(commentsService.removeById(commentId));
        }
        LambdaQueryWrapper<Comments> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comments::getParentId, commentId);
        commentsService.removeById(commentId);
        commentsService.remove(queryWrapper);
        return R.success();
    }

    @GetMapping("/getCommentByUserId")
    @ApiOperation(value = "获取用户发布的游记评论", response = Comments.class)
    public R getCommentByUserId() {
        return commentsService.getCommentByUserId();
    }

    @PutMapping("/likeComment/{commentId}")
    @ApiOperation(value = "用户点赞评论")
    public R likeComment(@PathVariable Long commentId) {
        return commentsService.likeComment(commentId);
    }
}

