package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Music;
import com.cxx.entity.R;
import com.cxx.service.MusicService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
/**
 * &#064;Title:  MusicController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/5/7 14:07
 * &#064;description:歌曲
 */
@RestController
@RequestMapping("/music")
public class MusicController {
    private final MusicService musicService;
    public MusicController(MusicService musicService) {
        this.musicService = musicService;
    }
    /**
     * 获取音乐列表的信息。
     * <p>该接口不需要接收任何参数，通过调用 {@code musicService.list()} 方法获取音乐列表，并将列表作为成功结果返回。</p>
     * @return R 返回一个结果对象，其中包含了操作是否成功及操作结果（音乐列表）。
     */
    @GetMapping("/getMusicList")
    public R getMusicList() {
        // 从musicService获取音乐列表
        LambdaQueryWrapper<Music> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Music::getId);
        final List<Music> list = musicService.list(queryWrapper);
        // 返回操作成功的结果，并附带音乐列表数据
        return R.success(list);
    }
}
