package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.Blog;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 游记表 Mapper 接口
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
public interface BlogMapper extends BaseMapper<Blog> {

    Integer getLikedCount(@Param("userId") Long userId);

    @Select("select * from blog where user_id = #{userId} and deleted=0 and type='游记'")
    List<Blog> getFriendsList(@Param("userId") Long userId);

    @Select("select * from blog where type='游记' and deleted=0 order by rand() limit #{count}")
    List<Blog> getBlogsRecommend(@Param("count") Integer count);

    /**
     * RAG 检索：根据关键词从标题/正文/地点/标签中检索高质量游记
     * 已内置「营销软文过滤」：排除含导游推荐/包车拼车推广/联系方式等特征的推广软文，
     * 避免污染 AI 回答。过滤只影响 RAG 检索结果，不删除原数据，可回滚。
     *
     * 注意：软文特征必须是「推广语境」的完整词组（如「当地导游」「导游推荐」「免费规划」），
     * 不能用单个名词「导游」「包车」，否则会误伤「避坑提醒」类内容（如"别信野导游"）。
     *
     * @param kw       单个关键词（外层循环拼 OR）
     * @param minLiked 最低点赞数阈值
     * @param limit    返回数量
     * @return 匹配的游记列表
     */
    @Select("SELECT id, user_id, title, content, location, tag, liked, create_time " +
            "FROM blog " +
            "WHERE status = true AND deleted = 0 AND liked >= #{minLiked} " +
            "  AND (title LIKE CONCAT('%',#{kw},'%') OR content LIKE CONCAT('%',#{kw},'%') " +
            "       OR location LIKE CONCAT('%',#{kw},'%') OR tag LIKE CONCAT('%',#{kw},'%')) " +
            // 营销软文过滤：只匹配「推广语境」完整词组，避免误伤避坑内容
            "  AND content NOT LIKE '%当地导游%' AND content NOT LIKE '%导游推荐%' " +
            "  AND content NOT LIKE '%介绍导游%' AND content NOT LIKE '%导游晶晶%' " +
            "  AND content NOT LIKE '%免费规划%' AND content NOT LIKE '%安排行程%' " +
            "  AND content NOT LIKE '%VIP购票%' AND content NOT LIKE '%纯玩团%' " +
            "  AND content NOT LIKE '%包车服务%' AND content NOT LIKE '%拼车服务%' " +
            "  AND content NOT LIKE '%加微信%' AND content NOT LIKE '%加V%' " +
            "  AND content NOT LIKE '%私信我%' AND content NOT LIKE '%微信咨询%' " +
            "ORDER BY liked DESC " +
            "LIMIT #{limit}")
    List<Blog> searchByKeyword(@Param("kw") String kw,
                               @Param("minLiked") int minLiked,
                               @Param("limit") int limit);
}
